# Templates de Relatórios — JasperReports

## Como usar

1. Crie/edite os arquivos `.jrxml` nesta pasta usando o **Jaspersoft Studio**
2. O `ReportService` compila o `.jrxml` direto do classpath na primeira geração, não é preciso gerar `.jasper`

## Arquivos esperados pelo ReportService

| Arquivo .jrxml                         | Relatório                              |
|----------------------------------------|----------------------------------------|
| `report_companies.jrxml`               | Relatório 1 — Empresas                 |
| `report_expiring_inspections.jrxml`    | Relatório 2 — Inspeções a vencer por mês |
| `report_overdue_inspections.jrxml`     | Relatório 3 — Inspeções vencidas       |

## Parâmetros disponíveis em todos os relatórios

Declare estes parâmetros no .jrxml para exibir no cabeçalho:

| Nome              | Tipo   | Conteúdo                          |
|-------------------|--------|-----------------------------------|
| `COMPANY_NAME`    | String | Razão social da empresa           |
| `COMPANY_CNPJ`    | String | CNPJ formatado (00.000.000/0000-00)|
| `GENERATED_AT`    | String | Data e hora de emissão (dd/MM/yyyy, HH:mm) |
| `LOGO`            | InputStream | Logo do sistema (`logo.png`, nesta pasta, cópia do `favicon.png` do frontend, que já tem os cantos arredondados) |

---

## Campos dos Data Sources (JRBeanCollectionDataSource)

### Relatório 1 — CompanyReportItemDTO
```
legalName, fantasyName, cnpj, abvtexSeal, isCustomer,
phone, mobilePhone, email,
street, number, complement, neighborhood, zipCode, city
```

### Relatório 2 — InspectionExpiringReportItemDTO
```
expirationYear   (Integer)  → usar como Group Expression: ano
expirationMonth  (Integer)  → usar como Group Expression: mês
customerName     (String)   → usar como Group Expression: cliente
inspectionDate   (LocalDate)
serviceName      (String)
serviceCategory  (ServiceCategory)
notes            (String)
expirationDate   (LocalDate)
artNumber, manufacturer, model, capacity (String)
cylinderCount, btu (Integer)
```
**Grupos sugeridos no .jrxml (em ordem):**
1. Group 1: `$F{expirationYear} + "-" + $F{expirationMonth}` → cabeçalho "Maio/2025"
2. Group 2: `$F{customerName}` → cabeçalho com nome do cliente

### Relatório 3 — InspectionOverdueReportItemDTO
```
customerName    (String)    → usar como Group Expression: cliente
inspectionDate  (LocalDate)
serviceName     (String)
serviceCategory (ServiceCategory)
notes           (String)
expirationDate  (LocalDate)
artNumber, manufacturer, model, capacity (String)
cylinderCount, btu (Integer)
```
**Grupo sugerido:**
1. Group 1: `$F{customerName}` → cabeçalho com nome do cliente
