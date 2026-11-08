package com.engenhariamaas.wartung.domain.abvtex;

import com.engenhariamaas.wartung.controllers.integration.receitaws.dto.ReceitaWsResponseDTO;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncPreviewDTO;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncPreviewDTO.NewCompany;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncPreviewDTO.SealChange;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncStatusDTO;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncStatusDTO.FailedCompany;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncStatusDTO.FailureReason;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncStatusDTO.RegisteredCompany;
import com.engenhariamaas.wartung.domain.address.dto.request.AddressRequestDTO;
import com.engenhariamaas.wartung.domain.city.City;
import com.engenhariamaas.wartung.domain.city.CityRepository;
import com.engenhariamaas.wartung.domain.customer.CustomerRepository;
import com.engenhariamaas.wartung.domain.customer.CustomerSealProjection;
import com.engenhariamaas.wartung.domain.customer.CustomerService;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerCreateRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.response.CustomerDetailResponseDTO;
import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.notification.NotificationService;
import com.engenhariamaas.wartung.domain.notification.NotificationType;
import com.engenhariamaas.wartung.infra.integration.abvtex.AbvtexEntry;
import com.engenhariamaas.wartung.infra.integration.abvtex.AbvtexListClient;
import com.engenhariamaas.wartung.infra.integration.abvtex.AbvtexListParser;
import com.engenhariamaas.wartung.infra.integration.receitaws.ReceitaWsService;
import jakarta.annotation.PreDestroy;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.text.Normalizer;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Mantém as empresas do sistema alinhadas à lista da ABVTEX: atualiza o selo de quem já está cadastrado, zera o
 * selo de quem saiu da lista e cadastra, como não cliente, as empresas novas das cidades que o sistema atende.
 * Os dados das empresas novas vêm da ReceitaWS, que aceita poucas consultas por minuto, então o cadastro
 * acontece em segundo plano e o andamento fica disponível em {@link #status()}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AbvtexSyncService {

    /** O PDF tem milhares de empresas; bem abaixo disso a leitura falhou e nada deve ser alterado. */
    private static final int MIN_ENTRIES = 1000;

    private static final Duration RATE_LIMIT_WAIT = Duration.ofMinutes(1);

    /** Falhas seguidas por indisponibilidade a partir das quais o cadastro é interrompido, pois a internet ou a ReceitaWS estão fora do ar. */
    private static final int MAX_CONSECUTIVE_UNAVAILABLE = 3;

    private final AbvtexListClient listClient;
    private final AbvtexListParser listParser;
    private final CustomerRepository customerRepository;
    private final CityRepository cityRepository;
    private final CustomerService customerService;
    private final ReceitaWsService receitaWsService;
    private final NotificationService notificationService;
    private final Validator validator;

    /** Espera entre as consultas à ReceitaWS, que aceita 3 por minuto na versão gratuita. Os testes a zeram para não demorarem. */
    private Duration requestInterval = Duration.ofSeconds(21);

    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicReference<AbvtexSyncStatusDTO> status = new AtomicReference<>(AbvtexSyncStatusDTO.idle());
    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "abvtex-sync");
        thread.setDaemon(true);
        return thread;
    });

    @PreDestroy
    void shutdown() {
        executor.shutdownNow();
    }

    public AbvtexSyncStatusDTO status() {
        return status.get();
    }

    /** Compara a lista atual com o banco, sem alterar nada. */
    public AbvtexSyncPreviewDTO preview() {
        List<AbvtexEntry> entries = readList();
        List<CustomerSealProjection> customers = customerRepository.findAllSeals();
        Map<String, AbvtexEntry> byCnpj = new HashMap<>();
        entries.forEach(entry -> byCnpj.put(entry.cnpj(), entry));

        List<SealChange> sealUpdates = customers.stream()
                .filter(customer -> byCnpj.containsKey(digitsOf(customer.getCnpj())))
                .filter(customer -> byCnpj.get(digitsOf(customer.getCnpj())).seal() != null)
                .filter(customer -> currentSealOf(customer) != byCnpj.get(digitsOf(customer.getCnpj())).seal())
                .map(customer -> sealChange(customer, byCnpj.get(digitsOf(customer.getCnpj())).seal()))
                .toList();

        List<SealChange> removedFromList = customers.stream()
                .filter(customer -> !byCnpj.containsKey(digitsOf(customer.getCnpj())))
                .filter(customer -> currentSealOf(customer) != AbvtexSealType.NAO_POSSUI)
                .map(customer -> sealChange(customer, AbvtexSealType.NAO_POSSUI))
                .toList();

        return new AbvtexSyncPreviewDTO(sealUpdates, removedFromList,
                newCompaniesOf(entries, customers));
    }

    /**
     * Atualiza os selos de imediato e cadastra as empresas novas em segundo plano. O plano é refeito aqui, em vez de
     * confiar no que o usuário viu, para que ele reflita a lista e o banco deste momento.
     */
    public AbvtexSyncStatusDTO start(Long userId) {
        if (!running.compareAndSet(false, true)) {
            throw new BusinessException("An ABVTEX sync is already running", "ABVTEX_SYNC_RUNNING");
        }

        try {
            AbvtexSyncPreviewDTO plan = preview();

            Map<Long, AbvtexSealType> seals = new HashMap<>();
            plan.sealUpdates().forEach(change -> seals.put(change.customerId(), change.to()));
            plan.removedFromList().forEach(change -> seals.put(change.customerId(), change.to()));
            customerService.updateAbvtexSeals(seals);

            status.set(AbvtexSyncStatusDTO.running(
                    plan.newCompanies().size(), plan.sealUpdates().size(), plan.removedFromList().size()));

            SecurityContext context = SecurityContextHolder.getContext();
            executor.submit(() -> registerNewCompanies(plan.newCompanies(), userId, context));
        } catch (RuntimeException ex) {
            running.set(false);
            throw ex;
        }

        return status.get();
    }

    private List<AbvtexEntry> readList() {
        List<AbvtexEntry> entries;
        try {
            entries = listParser.parse(listClient.download());
        } catch (Exception ex) {
            log.error("Could not download or read the ABVTEX list", ex);
            throw new BusinessException("The ABVTEX list could not be read", "ABVTEX_LIST_UNAVAILABLE");
        }

        if (entries.size() < MIN_ENTRIES) {
            log.error("ABVTEX list read with only {} entries; the PDF layout may have changed", entries.size());
            throw new BusinessException("The ABVTEX list could not be read", "ABVTEX_LIST_UNREADABLE");
        }

        return entries;
    }

    /** Empresas ainda não cadastradas cujo endereço termina em uma cidade do sistema, do mesmo estado. */
    private List<NewCompany> newCompaniesOf(List<AbvtexEntry> entries, List<CustomerSealProjection> customers) {
        Set<String> registered = new HashSet<>();
        customers.forEach(customer -> registered.add(digitsOf(customer.getCnpj())));

        List<City> cities = cityRepository.findAll();

        return entries.stream()
                .filter(entry -> entry.seal() != null && entry.state() != null)
                .filter(entry -> !registered.contains(entry.cnpj()))
                .map(entry -> cityOf(entry, cities)
                        .map(city -> new NewCompany(formatCnpj(entry.cnpj()), entry.legalName(), city.getName(), city.getId(), entry.seal()))
                        .orElse(null))
                .filter(Objects::nonNull)
                .toList();
    }

    private Optional<City> cityOf(AbvtexEntry entry, List<City> cities) {
        String address = " " + normalize(entry.address());
        return cities.stream()
                .filter(city -> city.getStateAbbreviation().equals(entry.state()))
                .filter(city -> address.endsWith(" " + normalize(city.getName())))
                .findFirst();
    }

    private void registerNewCompanies(List<NewCompany> companies, Long userId, SecurityContext context) {
        SecurityContextHolder.setContext(context);
        try {
            int unavailableInARow = 0;
            for (int i = 0; i < companies.size(); i++) {
                if (i > 0) {
                    Thread.sleep(requestInterval);
                }
                unavailableInARow = registerOne(companies.get(i)) == FailureReason.UNAVAILABLE
                        ? unavailableInARow + 1
                        : 0;
                if (unavailableInARow == MAX_CONSECUTIVE_UNAVAILABLE) {
                    log.warn("ABVTEX sync stopped after {} consecutive unavailable responses, {} company(ies) were not tried",
                            unavailableInARow, companies.size() - i - 1);
                    companies.subList(i + 1, companies.size())
                            .forEach(company -> fail(company, FailureReason.UNAVAILABLE));
                    break;
                }
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.warn("ABVTEX sync interrupted");
        } finally {
            AbvtexSyncStatusDTO result = status.updateAndGet(AbvtexSyncStatusDTO::finished);
            log.info("ABVTEX sync finished: {} company(ies) registered, {} failed, {} seal(s) updated, {} removed from the list",
                    result.registered().size(), result.failed().size(), result.sealsUpdated(), result.sealsRemoved());
            notifyResult(userId, result);
            SecurityContextHolder.clearContext();
            running.set(false);
        }
    }

    /** Cadastra a empresa ou registra o motivo de não ter sido possível, sem interromper as demais. Devolve o motivo da falha, ou nulo se cadastrou. */
    private FailureReason registerOne(NewCompany company) {
        try {
            ReceitaWsResponseDTO data = fetchFromReceita(company.cnpj());
            CustomerDetailResponseDTO created = customerService.createNonCustomer(requestOf(data, company));
            status.updateAndGet(current -> current.withRegistered(new RegisteredCompany(
                    created.id(), created.legalName(), created.cnpj(), company.city())));
            return null;
        } catch (RegistrationFailure ex) {
            return fail(company, ex.reason);
        } catch (EntityNotFoundException ex) {
            return fail(company, FailureReason.NOT_FOUND_ON_RECEITA);
        } catch (Exception ex) {
            log.warn("ABVTEX sync could not register {}", company.cnpj(), ex);
            return fail(company, FailureReason.UNAVAILABLE);
        }
    }

    /** Registra a empresa como não cadastrada e devolve o motivo. */
    private FailureReason fail(NewCompany company, FailureReason reason) {
        log.warn("ABVTEX sync skipped {}: {}", company.cnpj(), reason);
        status.updateAndGet(current -> current.withFailed(
                new FailedCompany(company.cnpj(), company.legalName(), company.city(), reason)));
        return reason;
    }

    /** Ao bater no limite da ReceitaWS, espera um minuto e tenta uma vez mais. */
    private ReceitaWsResponseDTO fetchFromReceita(String cnpj) throws InterruptedException {
        try {
            return receitaWsService.findByCnpj(cnpj);
        } catch (HttpClientErrorException.TooManyRequests ex) {
            log.warn("ReceitaWS rate limit reached; waiting before retrying {}", cnpj);
            Thread.sleep(RATE_LIMIT_WAIT);
            return receitaWsService.findByCnpj(cnpj);
        }
    }

    /** Quando o CEP da Receita não resolve a cidade, vale a cidade do endereço da lista, que já é uma cidade do sistema. */
    private CustomerCreateRequestDTO requestOf(ReceitaWsResponseDTO data, NewCompany company) {
        String zipCode = formatZipCode(data.zipCode());

        if (data.street() == null || data.street().isBlank()) {
            throw new RegistrationFailure(FailureReason.MISSING_STREET);
        }
        if (zipCode == null) {
            throw new RegistrationFailure(FailureReason.INVALID_ZIP_CODE);
        }

        String phoneDigits = withNinthDigit(digitsOf(firstPhoneOf(data.phone())));

        CustomerCreateRequestDTO request = new CustomerCreateRequestDTO(
                data.fantasyName(),
                data.legalName() != null && !data.legalName().isBlank() ? data.legalName() : company.legalName(),
                company.cnpj(),
                phoneDigits.length() == 10 ? formatPhone(phoneDigits) : null,
                phoneDigits.length() == 11 ? formatMobile(phoneDigits) : null,
                data.email(),
                company.seal(),
                new AddressRequestDTO(data.street(), data.complement(), data.neighborhood(), data.number(),
                        zipCode, data.cityId() != null ? data.cityId() : company.cityId()));
        requireValid(request, company);
        return request;
    }

    /** Os dados da Receita não passam pela validação da API, então campo longo demais ou e-mail malformado só falharia no banco. */
    private void requireValid(CustomerCreateRequestDTO request, NewCompany company) {
        Set<ConstraintViolation<CustomerCreateRequestDTO>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            log.warn("ABVTEX sync: Receita data of {} is invalid in {}", company.cnpj(),
                    violations.stream().map(violation -> violation.getPropertyPath().toString()).sorted().toList());
            throw new RegistrationFailure(FailureReason.INVALID_DATA);
        }
    }

    private void notifyResult(Long userId, AbvtexSyncStatusDTO result) {
        try {
            notificationService.create(userId, NotificationType.ABVTEX_SYNC_FINISHED,
                    "Sincronização da ABVTEX concluída", resultMessageOf(result), null);
        } catch (Exception ex) {
            log.error("Failed to notify user {} about the ABVTEX sync", userId, ex);
        }
    }

    /** Uma linha por resultado que ocorreu, ou o aviso de que nada mudou quando todos são zero. */
    static String resultMessageOf(AbvtexSyncStatusDTO result) {
        List<String> lines = new ArrayList<>();
        if (!result.registered().isEmpty()) {
            lines.add("%d empresa(s) cadastrada(s)".formatted(result.registered().size()));
        }
        if (result.sealsUpdated() > 0) {
            lines.add("%d selo(s) atualizado(s)".formatted(result.sealsUpdated()));
        }
        if (result.sealsRemoved() > 0) {
            lines.add("%d empresa(s) com selo cancelado ou suspenso".formatted(result.sealsRemoved()));
        }
        if (!result.failed().isEmpty()) {
            lines.add("%d empresa(s) não cadastrada(s)".formatted(result.failed().size()));
        }
        return lines.isEmpty()
                ? "Nenhuma alteração foi necessária, o sistema já estava de acordo com a lista da ABVTEX."
                : String.join("\n", lines);
    }

    /** Empresa que a Receita devolveu sem o que o cadastro exige, com o motivo para o resumo. */
    private static class RegistrationFailure extends RuntimeException {

        private final FailureReason reason;

        RegistrationFailure(FailureReason reason) {
            super(reason.name());
            this.reason = reason;
        }
    }

    private static SealChange sealChange(CustomerSealProjection customer, AbvtexSealType to) {
        return new SealChange(customer.getId(), customer.getLegalName(), customer.getCnpj(),
                currentSealOf(customer), to);
    }

    /** Empresa sem selo gravado conta como NAO_POSSUI, como a listagem já faz. */
    private static AbvtexSealType currentSealOf(CustomerSealProjection customer) {
        return customer.getAbvtexSeal() != null ? customer.getAbvtexSeal() : AbvtexSealType.NAO_POSSUI;
    }

    private static String firstPhoneOf(String phones) {
        return phones == null ? "" : phones.split("/")[0];
    }

    /** Celular antigo, de 8 dígitos (começa em 6 a 9), ganha o nono dígito; telefone fixo começa em 2 a 5. */
    private static String withNinthDigit(String digits) {
        return digits.length() == 10 && digits.charAt(2) >= '6'
                ? digits.substring(0, 2) + "9" + digits.substring(2)
                : digits;
    }

    private static String digitsOf(String text) {
        return text == null ? "" : text.replaceAll("\\D", "");
    }

    private static String formatCnpj(String digits) {
        return "%s.%s.%s/%s-%s".formatted(digits.substring(0, 2), digits.substring(2, 5), digits.substring(5, 8),
                digits.substring(8, 12), digits.substring(12));
    }

    private static String formatZipCode(String zipCode) {
        String digits = digitsOf(zipCode);
        return digits.length() == 8 ? digits.substring(0, 5) + "-" + digits.substring(5) : null;
    }

    private static String formatPhone(String digits) {
        return "(%s) %s-%s".formatted(digits.substring(0, 2), digits.substring(2, 6), digits.substring(6));
    }

    private static String formatMobile(String digits) {
        return "(%s) %s-%s".formatted(digits.substring(0, 2), digits.substring(2, 7), digits.substring(7));
    }

    /** Minúsculas, sem acento e sem pontuação, para comparar a cidade do PDF (sem acento) com a do banco. */
    private static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", " ")
                .strip();
    }
}
