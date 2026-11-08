package com.engenhariamaas.wartung.domain.abvtex;

import com.engenhariamaas.wartung.controllers.integration.receitaws.dto.ReceitaWsResponseDTO;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncPreviewDTO;
import com.engenhariamaas.wartung.domain.abvtex.dto.AbvtexSyncStatusDTO;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AbvtexSyncServiceTest {

    @Mock
    private AbvtexListClient listClient;
    @Mock
    private AbvtexListParser listParser;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private CityRepository cityRepository;
    @Mock
    private CustomerService customerService;
    @Mock
    private ReceitaWsService receitaWsService;
    @Mock
    private NotificationService notificationService;
    @Spy
    private Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @InjectMocks
    private AbvtexSyncService service;

    private static CustomerSealProjection customer(Long id, String cnpj, String legalName, AbvtexSealType seal) {
        return new CustomerSealProjection() {
            public Long getId() { return id; }
            public String getCnpj() { return cnpj; }
            public String getLegalName() { return legalName; }
            public AbvtexSealType getAbvtexSeal() { return seal; }
        };
    }

    private static AbvtexEntry entry(String cnpj, String state, String address, AbvtexSealType seal) {
        return new AbvtexEntry(cnpj, state, "EMPRESA " + cnpj, address, seal);
    }

    /** A lista real tem milhares de empresas; abaixo do mínimo a leitura é rejeitada, então o teste completa o volume. */
    private void givenList(AbvtexEntry... specific) throws Exception {
        List<AbvtexEntry> entries = new ArrayList<>(List.of(specific));
        for (int i = 0; i < 1000; i++) {
            entries.add(entry(String.format("9%013d", i), "SP", "R TESTE, 1 - Sao Paulo", AbvtexSealType.BRONZE));
        }
        when(listClient.download()).thenReturn(new byte[0]);
        when(listParser.parse(any())).thenReturn(entries);
    }

    private void givenCities(City... cities) {
        when(cityRepository.findAll()).thenReturn(List.of(cities));
    }

    /** A espera real entre consultas é de segundos, então os testes que cadastram várias empresas a zeram. */
    private void givenNoWaitBetweenRequests() {
        ReflectionTestUtils.setField(service, "requestInterval", Duration.ZERO);
    }

    @Test
    void previewShouldListTheSealUpdatesOfRegisteredCompaniesWhoseSealChanged() throws Exception {
        givenList(entry("11111111000111", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO),
                entry("22222222000122", "SC", "R B, 2 - Blumenau", AbvtexSealType.PRATA));
        givenCities();
        when(customerRepository.findAllSeals()).thenReturn(List.of(
                customer(1L, "11.111.111/0001-11", "Primeira", AbvtexSealType.PRATA),
                customer(2L, "22.222.222/0001-22", "Segunda", AbvtexSealType.PRATA)));

        AbvtexSyncPreviewDTO preview = service.preview();

        assertThat(preview.sealUpdates()).singleElement().satisfies(change -> {
            assertThat(change.customerId()).isEqualTo(1L);
            assertThat(change.from()).isEqualTo(AbvtexSealType.PRATA);
            assertThat(change.to()).isEqualTo(AbvtexSealType.OURO);
        });
    }

    @Test
    void previewShouldZeroTheSealOfCompaniesThatLeftTheList() throws Exception {
        givenList();
        givenCities();
        when(customerRepository.findAllSeals()).thenReturn(List.of(
                customer(1L, "33.333.333/0001-33", "Saiu da lista", AbvtexSealType.OURO),
                customer(2L, "44.444.444/0001-44", "Já sem selo", AbvtexSealType.NAO_POSSUI),
                customer(3L, "55.555.555/0001-55", "Sem selo gravado", null)));

        AbvtexSyncPreviewDTO preview = service.preview();

        assertThat(preview.removedFromList()).singleElement().satisfies(change -> {
            assertThat(change.customerId()).isEqualTo(1L);
            assertThat(change.to()).isEqualTo(AbvtexSealType.NAO_POSSUI);
        });
    }

    @Test
    void previewShouldOfferOnlyNewCompaniesOfRegisteredCitiesIgnoringAccentsAndCase() throws Exception {
        givenList(
                entry("11111111000111", "SC", "R A, 1 - Timbo", AbvtexSealType.OURO),
                entry("22222222000122", "SC", "R B, 2 - Criciuma", AbvtexSealType.OURO),
                entry("33333333000133", "PR", "R C, 3 - Timbo", AbvtexSealType.OURO),
                entry("44444444000144", "SC", "R D, 4 - Blumenau", AbvtexSealType.PRATA));
        givenCities(new City(1L, "Timbó", 4218509, "SC"), new City(2L, "Blumenau", 4202404, "SC"));
        when(customerRepository.findAllSeals()).thenReturn(List.of(
                customer(9L, "44.444.444/0001-44", "Já cadastrada", AbvtexSealType.PRATA)));

        AbvtexSyncPreviewDTO preview = service.preview();

        assertThat(preview.newCompanies()).singleElement().satisfies(company -> {
            assertThat(company.cnpj()).isEqualTo("11.111.111/0001-11");
            assertThat(company.city()).isEqualTo("Timbó");
            assertThat(company.seal()).isEqualTo(AbvtexSealType.OURO);
        });
    }

    @Test
    void previewShouldRejectAListThatWasReadWithTooFewCompanies() throws Exception {
        when(listClient.download()).thenReturn(new byte[0]);
        when(listParser.parse(any())).thenReturn(List.of(entry("11111111000111", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO)));

        assertThatThrownBy(() -> service.preview())
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("could not be read");
    }

    @Test
    void startShouldApplyTheSealChangesAndFinishWhenThereAreNoNewCompanies() throws Exception {
        givenList(entry("11111111000111", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO));
        givenCities();
        when(customerRepository.findAllSeals()).thenReturn(List.of(
                customer(1L, "11.111.111/0001-11", "Primeira", AbvtexSealType.PRATA),
                customer(2L, "33.333.333/0001-33", "Saiu da lista", AbvtexSealType.BRONZE)));

        AbvtexSyncStatusDTO started = service.start(7L);

        ArgumentCaptor<Map<Long, AbvtexSealType>> seals = ArgumentCaptor.forClass(Map.class);
        verify(customerService).updateAbvtexSeals(seals.capture());
        assertThat(seals.getValue()).containsEntry(1L, AbvtexSealType.OURO).containsEntry(2L, AbvtexSealType.NAO_POSSUI);
        assertThat(started.sealsUpdated()).isEqualTo(1);
        assertThat(started.sealsRemoved()).isEqualTo(1);

        verify(notificationService, timeout(2000)).create(
                eq(7L), eq(NotificationType.ABVTEX_SYNC_FINISHED), any(), any(), eq(null));
        assertThat(service.status().state()).isEqualTo(AbvtexSyncStatusDTO.State.FINISHED);
    }

    @Test
    void startShouldReportAsFailedTheNewCompanyWhoseReceitaAddressIsIncomplete() throws Exception {
        givenList(entry("11111111000111", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO));
        givenCities(new City(2L, "Blumenau", 4202404, "SC"));
        when(customerRepository.findAllSeals()).thenReturn(List.of());
        when(receitaWsService.findByCnpj("11.111.111/0001-11")).thenReturn(new ReceitaWsResponseDTO(
                "Fantasia", "Empresa", "11.111.111/0001-11", null, null, "RUA A", null, null, "1", "89000", 5L));

        service.start(7L);

        verify(notificationService, timeout(2000)).create(any(), any(), any(), any(), any());
        AbvtexSyncStatusDTO result = service.status();
        assertThat(result.registered()).isEmpty();
        assertThat(result.failed()).singleElement().satisfies(failure -> {
            assertThat(failure.cnpj()).isEqualTo("11.111.111/0001-11");
            assertThat(failure.city()).isEqualTo("Blumenau");
            assertThat(failure.reason()).isEqualTo(AbvtexSyncStatusDTO.FailureReason.INVALID_ZIP_CODE);
        });
    }

    @Test
    void resultMessageOfShouldListOnlyWhatChanged() {
        AbvtexSyncStatusDTO result = new AbvtexSyncStatusDTO(AbvtexSyncStatusDTO.State.FINISHED, 1, 0, 2,
                List.of(new AbvtexSyncStatusDTO.RegisteredCompany(1L, "Empresa", "11.111.111/0001-11", "Blumenau")),
                List.of());

        assertThat(AbvtexSyncService.resultMessageOf(result))
                .isEqualTo("1 empresa(s) cadastrada(s)\n2 empresa(s) com selo cancelado ou suspenso");
    }

    @Test
    void resultMessageOfShouldSayNothingChangedWhenEveryCountIsZero() {
        AbvtexSyncStatusDTO result = new AbvtexSyncStatusDTO(AbvtexSyncStatusDTO.State.FINISHED, 0, 0, 0,
                List.of(), List.of());

        assertThat(AbvtexSyncService.resultMessageOf(result))
                .isEqualTo("Nenhuma alteração foi necessária, o sistema já estava de acordo com a lista da ABVTEX.");
    }

    @Test
    void startShouldReportAsFailedTheNewCompanyWhoseReceitaDataDoesNotFitTheColumns() throws Exception {
        givenList(entry("11111111000111", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO));
        givenCities(new City(2L, "Blumenau", 4202404, "SC"));
        when(customerRepository.findAllSeals()).thenReturn(List.of());
        when(receitaWsService.findByCnpj("11.111.111/0001-11")).thenReturn(new ReceitaWsResponseDTO(
                "Fantasia", "Empresa", "11.111.111/0001-11", null, null, "R".repeat(101), null, "Centro", "1", "89.000-000", 2L));

        service.start(7L);

        verify(notificationService, timeout(2000)).create(any(), any(), any(), any(), any());
        verify(customerService, never()).createNonCustomer(any());
        assertThat(service.status().failed()).singleElement().satisfies(failure ->
                assertThat(failure.reason()).isEqualTo(AbvtexSyncStatusDTO.FailureReason.INVALID_DATA));
    }

    @Test
    void startShouldReportAsFailedTheNewCompanyWhoseReceitaEmailIsMalformed() throws Exception {
        givenList(entry("11111111000111", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO));
        givenCities(new City(2L, "Blumenau", 4202404, "SC"));
        when(customerRepository.findAllSeals()).thenReturn(List.of());
        when(receitaWsService.findByCnpj("11.111.111/0001-11")).thenReturn(new ReceitaWsResponseDTO(
                "Fantasia", "Empresa", "11.111.111/0001-11", null, "sem arroba", "RUA A", null, "Centro", "1", "89.000-000", 2L));

        service.start(7L);

        verify(notificationService, timeout(2000)).create(any(), any(), any(), any(), any());
        assertThat(service.status().failed()).singleElement().satisfies(failure ->
                assertThat(failure.reason()).isEqualTo(AbvtexSyncStatusDTO.FailureReason.INVALID_DATA));
    }

    @Test
    void startShouldUseTheCityOfTheListWhenTheReceitaZipCodeDoesNotResolveACity() throws Exception {
        givenList(entry("11111111000111", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO));
        givenCities(new City(2L, "Blumenau", 4202404, "SC"));
        when(customerRepository.findAllSeals()).thenReturn(List.of());
        when(receitaWsService.findByCnpj("11.111.111/0001-11")).thenReturn(new ReceitaWsResponseDTO(
                "Fantasia", "Empresa", "11.111.111/0001-11", null, null, "RUA A", null, "Centro", "1", "89.000-000", null));
        when(customerService.createNonCustomer(any())).thenReturn(new CustomerDetailResponseDTO(
                50L, "Fantasia", "Empresa", "11.111.111/0001-11", null, null, null, false, true, AbvtexSealType.OURO,
                null, null, null, List.of()));

        service.start(7L);

        verify(notificationService, timeout(2000)).create(any(), any(), any(), any(), any());
        ArgumentCaptor<CustomerCreateRequestDTO> request = ArgumentCaptor.forClass(CustomerCreateRequestDTO.class);
        verify(customerService).createNonCustomer(request.capture());
        assertThat(request.getValue().address().cityId()).isEqualTo(2L);
        assertThat(service.status().failed()).isEmpty();
    }

    @Test
    void startShouldReportAsRegisteredTheNewCompanyRegisteredFromTheReceita() throws Exception {
        givenList(entry("11111111000111", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO));
        givenCities(new City(2L, "Blumenau", 4202404, "SC"));
        when(customerRepository.findAllSeals()).thenReturn(List.of());
        when(receitaWsService.findByCnpj("11.111.111/0001-11")).thenReturn(new ReceitaWsResponseDTO(
                "Fantasia", "Empresa", "11.111.111/0001-11", "(47) 3333-4444", "a@b.com", "RUA A", null, "Centro", "1", "89.000-000", 2L));
        when(customerService.createNonCustomer(any())).thenReturn(new CustomerDetailResponseDTO(
                50L, "Fantasia", "Empresa", "11.111.111/0001-11", null, null, null, false, true, AbvtexSealType.OURO,
                null, null, null, List.of()));

        service.start(7L);

        verify(notificationService, timeout(2000)).create(any(), any(), any(), any(), any());
        assertThat(service.status().registered()).singleElement().satisfies(company -> {
            assertThat(company.customerId()).isEqualTo(50L);
            assertThat(company.city()).isEqualTo("Blumenau");
        });
        assertThat(service.status().failed()).isEmpty();
    }

    @Test
    void startShouldStopTryingAfterConsecutiveUnavailableResponsesAndReportTheRestAsUnavailable() throws Exception {
        givenNoWaitBetweenRequests();
        givenList(
                entry("11111111000111", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO),
                entry("22222222000122", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO),
                entry("33333333000133", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO),
                entry("44444444000144", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO),
                entry("55555555000155", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO));
        givenCities(new City(2L, "Blumenau", 4202404, "SC"));
        when(customerRepository.findAllSeals()).thenReturn(List.of());
        when(receitaWsService.findByCnpj(any())).thenThrow(new IllegalStateException("sem internet"));

        service.start(7L);

        verify(notificationService, timeout(2000)).create(any(), any(), any(), any(), any());
        verify(receitaWsService, times(3)).findByCnpj(any());
        assertThat(service.status().registered()).isEmpty();
        assertThat(service.status().failed())
                .hasSize(5)
                .allSatisfy(failure -> assertThat(failure.reason())
                        .isEqualTo(AbvtexSyncStatusDTO.FailureReason.UNAVAILABLE));
    }

    @Test
    void startShouldKeepTryingWhenAnUnavailableResponseIsFollowedBySuccess() throws Exception {
        givenNoWaitBetweenRequests();
        givenList(
                entry("11111111000111", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO),
                entry("22222222000122", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO),
                entry("33333333000133", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO),
                entry("44444444000144", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO),
                entry("55555555000155", "SC", "R A, 1 - Blumenau", AbvtexSealType.OURO));
        givenCities(new City(2L, "Blumenau", 4202404, "SC"));
        when(customerRepository.findAllSeals()).thenReturn(List.of());
        ReceitaWsResponseDTO valid = new ReceitaWsResponseDTO(
                "Fantasia", "Empresa", "11.111.111/0001-11", "(47) 3333-4444", "a@b.com", "RUA A", null, "Centro", "1", "89.000-000", 2L);
        when(receitaWsService.findByCnpj(any()))
                .thenThrow(new IllegalStateException("sem internet"))
                .thenThrow(new IllegalStateException("sem internet"))
                .thenReturn(valid)
                .thenThrow(new IllegalStateException("sem internet"))
                .thenThrow(new IllegalStateException("sem internet"));
        when(customerService.createNonCustomer(any())).thenReturn(new CustomerDetailResponseDTO(
                50L, "Fantasia", "Empresa", "11.111.111/0001-11", null, null, null, false, true, AbvtexSealType.OURO,
                null, null, null, List.of()));

        service.start(7L);

        verify(notificationService, timeout(2000)).create(any(), any(), any(), any(), any());
        verify(receitaWsService, times(5)).findByCnpj(any());
        assertThat(service.status().registered()).hasSize(1);
        assertThat(service.status().failed()).hasSize(4);
    }
}
