# Templates de Relatórios — JasperReports

## Como usar

1. Crie/edite os arquivos `.jrxml` nesta pasta usando o **Jaspersoft Studio**
2. Compile para `.jasper` via `Project > Build All` ou clique direito no `.jrxml` > `Compile Report`
3. Coloque o `.jasper` gerado nesta mesma pasta (`src/main/resources/reports/`)
4. O Spring Boot vai incluir os `.jasper` no classpath automaticamente

## Arquivos esperados pelo ReportService

| Arquivo .jasper                        | Relatório                              |
|----------------------------------------|----------------------------------------|
| `report_companies.jasper`              | Relatório 1 — Empresas                 |
| `report_expiring_inspections.jasper`   | Relatório 2 — Vencimentos por mês      |
| `report_overdue_inspections.jasper`    | Relatório 3 — Inspeções vencidas       |

## Parâmetros disponíveis em todos os relatórios

Declare estes parâmetros no .jrxml para exibir no cabeçalho:

| Nome              | Tipo   | Conteúdo                          |
|-------------------|--------|-----------------------------------|
| `COMPANY_NAME`    | String | Razão social da empresa           |
| `COMPANY_CNPJ`    | String | CNPJ formatado (00.000.000/0000-00)|
| `GENERATED_AT`    | String | Data de emissão (dd/MM/yyyy)      |

## Parâmetros exclusivos por relatório

### Relatório 1 — Empresas
| Nome                | Tipo   | Exemplo                  |
|---------------------|--------|--------------------------|
| `FILTER_IS_CUSTOMER`| String | "Apenas clientes"        |
| `FILTER_ABVTEX`     | String | "OURO" ou "Todos"        |
| `FILTER_CITY`       | String | "São Paulo" ou "Todas"   |

### Relatório 2 — Vencimentos
| Nome            | Tipo   | Exemplo              |
|-----------------|--------|----------------------|
| `REPORT_PERIOD` | String | "Próximos 12 meses"  |

### Relatório 3 — Vencidas
| Nome          | Tipo   | Exemplo       |
|---------------|--------|---------------|
| `REPORT_DATE` | String | "02/05/2026"  |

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
notes            (String)
expirationDate   (LocalDate)
```
**Grupos sugeridos no .jrxml (em ordem):**
1. Group 1: `$F{expirationYear} + "-" + $F{expirationMonth}` → cabeçalho "Maio/2025"
2. Group 2: `$F{customerName}` → cabeçalho com nome do cliente

### Relatório 3 — InspectionOverdueReportItemDTO
```
customerName    (String)    → usar como Group Expression: cliente
inspectionDate  (LocalDate)
serviceName     (String)
notes           (String)
expirationDate  (LocalDate)
```
**Grupo sugerido:**
1. Group 1: `$F{customerName}` → cabeçalho com nome do cliente
