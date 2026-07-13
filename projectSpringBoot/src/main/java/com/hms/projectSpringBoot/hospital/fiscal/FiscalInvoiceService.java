package com.hms.projectSpringBoot.hospital.fiscal;

import com.hms.projectSpringBoot.hospital.dto.FiscalProfileDto;
import com.hms.projectSpringBoot.hospital.entity.Bill;
import com.hms.projectSpringBoot.hospital.entity.BillStatus;
import com.hms.projectSpringBoot.hospital.entity.ClinicFiscalProfile;
import com.hms.projectSpringBoot.hospital.entity.InvoiceType;
import com.hms.projectSpringBoot.hospital.repository.BillRepository;
import com.hms.projectSpringBoot.hospital.repository.ClinicFiscalProfileRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

/**
 * Moroccan legal invoicing: clinic ICE/IF profile, sequential numbers, HT/TVA/TTC.
 */
@Service
public class FiscalInvoiceService {

    private static final ZoneId CASABLANCA = ZoneId.of("Africa/Casablanca");
    private static final List<Integer> TVA_RATES = List.of(0, 7, 10, 14, 20);

    private final ClinicFiscalProfileRepository profileRepository;
    private final InvoiceNumberGenerator numberGenerator;
    private final BillRepository billRepository;

    public FiscalInvoiceService(
            ClinicFiscalProfileRepository profileRepository,
            InvoiceNumberGenerator numberGenerator,
            BillRepository billRepository) {
        this.profileRepository = profileRepository;
        this.numberGenerator = numberGenerator;
        this.billRepository = billRepository;
    }

    public ApiResponse getProfile() {
        ApiResponse res = new ApiResponse();
        ClinicFiscalProfile p = requireProfile();
        res.setData("profile", toDto(p));
        res.setData("allowedTvaRates", TVA_RATES);
        res.setData("currency", "MAD");
        res.setData("amountUnit", "MAD whole dirhams (not centimes)");
        res.success("Fiscal profile");
        return res;
    }

    @Transactional
    public ApiResponse updateProfile(FiscalProfileDto dto) {
        ApiResponse res = new ApiResponse();
        User current = SecurityUtils.currentUser();
        if (!SecurityUtils.isAdmin(current)) {
            return res.error("Only ADMIN can update fiscal profile");
        }
        if (dto == null || dto.getLegalName() == null || dto.getLegalName().isBlank()) {
            return res.error("legalName is required");
        }
        if (dto.getIce() == null || !dto.getIce().matches("\\d{15}")) {
            return res.error("ICE must be exactly 15 digits");
        }
        ClinicFiscalProfile p = profileRepository.findFirstByActiveTrueOrderByIdAsc()
                .orElseGet(ClinicFiscalProfile::new);
        p.setTenantId(resolveTenantId(current, p.getTenantId()));
        p.setLegalName(dto.getLegalName().trim());
        p.setTradeName(dto.getTradeName());
        p.setIce(dto.getIce().trim());
        p.setIfTaxId(dto.getIfTaxId());
        p.setRc(dto.getRc());
        p.setPatente(dto.getPatente());
        p.setCnss(dto.getCnss());
        if (dto.getAddressLine() != null && !dto.getAddressLine().isBlank()) {
            p.setAddressLine(dto.getAddressLine());
        } else if (p.getAddressLine() == null) {
            p.setAddressLine("Casablanca, Maroc");
        }
        p.setCity(dto.getCity() != null ? dto.getCity() : "Casablanca");
        p.setPostalCode(dto.getPostalCode());
        p.setCountry(dto.getCountry() != null ? dto.getCountry() : "Maroc");
        p.setPhone(dto.getPhone());
        p.setEmail(dto.getEmail());
        p.setWebsite(dto.getWebsite());
        p.setCapitalMad(dto.getCapitalMad());
        p.setDefaultTvaRate(MoroccanVatCalculator.normalizeRate(dto.getDefaultTvaRate(), 20));
        if (dto.getInvoicePrefix() != null && !dto.getInvoicePrefix().isBlank()) {
            p.setInvoicePrefix(dto.getInvoicePrefix().trim().toUpperCase());
        } else if (p.getInvoicePrefix() == null) {
            p.setInvoicePrefix("FAC");
        }
        p.setLegalFooter(dto.getLegalFooter());
        p.setBankRib(dto.getBankRib());
        p.setBankName(dto.getBankName());
        p.setCurrency("MAD");
        p.setActive(true);
        LocalDateTime now = LocalDateTime.now(CASABLANCA);
        if (p.getCreatedAt() == null) {
            p.setCreatedAt(now);
        }
        p.setUpdatedAt(now);
        profileRepository.save(p);
        res.setData("profile", toDto(p));
        res.success("Fiscal profile updated");
        return res;
    }

    /**
     * Apply Moroccan fiscal rules to a bill: HT/TVA/TTC + sequential number + seller snapshot.
     * Idempotent if already finalized (returns existing number).
     */
    @Transactional
    public Bill finalizeBill(Bill bill, Integer tvaRateOverride, boolean amountIsTtc) {
        if (bill == null) {
            throw new IllegalArgumentException("Bill is required");
        }
        if (bill.isFiscalFinalized() && bill.getInvoiceNumber() != null) {
            return bill;
        }

        ClinicFiscalProfile profile = requireProfile();
        int rate = MoroccanVatCalculator.normalizeRate(
                tvaRateOverride != null ? tvaRateOverride : bill.getTvaRate() > 0 ? bill.getTvaRate() : null,
                profile.getDefaultTvaRate());

        int base = bill.getTotalAmount() > 0 ? bill.getTotalAmount()
                : (bill.getAmountTtc() > 0 ? bill.getAmountTtc() : bill.getAmountHt());
        MoroccanVatCalculator.VatBreakdown vat = amountIsTtc
                ? MoroccanVatCalculator.fromTtc(base, rate)
                : MoroccanVatCalculator.fromHt(base > 0 ? base : bill.getAmountHt(), rate);

        bill.setTvaRate(vat.ratePercent());
        bill.setAmountHt(vat.ht());
        bill.setAmountTva(vat.tva());
        bill.setAmountTtc(vat.ttc());
        bill.setTotalAmount(vat.ttc());
        bill.setCurrency("MAD");
        if (bill.getBalance() == 0 && bill.getAmountPaid() == 0) {
            bill.setBalance(vat.ttc());
        }
        if (bill.getInvoiceType() == null || bill.getInvoiceType().isBlank()) {
            bill.setInvoiceType(InvoiceType.INVOICE.name());
        }
        bill.setSellerSnapshot(buildSellerSnapshot(profile));
        if (bill.getInvoiceNumber() == null || bill.getInvoiceNumber().isBlank()) {
            String prefix = InvoiceType.CREDIT_NOTE.name().equalsIgnoreCase(bill.getInvoiceType())
                    ? "AVO"
                    : profile.getInvoicePrefix();
            bill.setInvoiceNumber(numberGenerator.nextNumber(prefix));
        }
        bill.setFiscalFinalized(true);
        if (bill.getStatus() == null || bill.getStatus() == BillStatus.DRAFT) {
            bill.setStatus(BillStatus.ISSUED);
        }
        bill.setUpdatedAt(LocalDateTime.now(CASABLANCA));
        return bill;
    }

    @Transactional
    public ApiResponse createCreditNote(Long originalBillId, String reason) {
        ApiResponse res = new ApiResponse();
        User current = SecurityUtils.currentUser();
        if (SecurityUtils.isPatient(current)
                || (!SecurityUtils.isAdmin(current)
                && !SecurityUtils.isPharmacist(current)
                && !SecurityUtils.isRole(current, Role.RECEPTIONIST))) {
            return res.error("Access denied");
        }
        Bill original = billRepository.findDetailedById(originalBillId).orElse(null);
        if (original == null) {
            return res.error("Original invoice not found");
        }
        if (!original.isFiscalFinalized()) {
            return res.error("Original bill is not fiscally finalized");
        }

        Bill avoir = new Bill();
        avoir.setTenantId(original.getTenantId());
        avoir.setInvoiceType(InvoiceType.CREDIT_NOTE.name());
        avoir.setRelatedInvoiceId(original.getId());
        avoir.setName(original.getName());
        avoir.setPhone(original.getPhone());
        avoir.setEmail(original.getEmail());
        avoir.setAddress(original.getAddress());
        avoir.setInvoiceDate(new java.sql.Date(System.currentTimeMillis()));
        avoir.setDescription(reason != null ? reason : "Avoir sur " + original.getInvoiceNumber());
        avoir.setCurrency("MAD");
        avoir.setTotalAmount(original.getAmountTtc());
        avoir.setAmountPaid(0);
        avoir.setBalance(0);
        avoir.setPatient(original.getPatient());
        avoir.setDoctor(original.getDoctor());
        avoir.setPharmacist(original.getPharmacist());
        avoir.setClientIce(original.getClientIce());
        avoir.setClientIf(original.getClientIf());
        avoir.setCreatedAt(LocalDateTime.now(CASABLANCA));

        finalizeBill(avoir, original.getTvaRate(), true);
        // Credit note amounts stored as positive TTC with type CREDIT_NOTE (display as negative in UI)
        billRepository.save(avoir);

        res.setData("creditNote", Map.of(
                "id", avoir.getId(),
                "invoiceNumber", avoir.getInvoiceNumber(),
                "invoiceType", avoir.getInvoiceType(),
                "relatedInvoiceId", original.getId(),
                "relatedInvoiceNumber", original.getInvoiceNumber(),
                "amountHt", avoir.getAmountHt(),
                "amountTva", avoir.getAmountTva(),
                "amountTtc", avoir.getAmountTtc(),
                "tvaRate", avoir.getTvaRate(),
                "currency", "MAD"
        ));
        res.success("Credit note (avoir) created");
        return res;
    }

    public ApiResponse legalChecklist() {
        ApiResponse res = new ApiResponse();
        ClinicFiscalProfile p = profileRepository.findFirstByActiveTrueOrderByIdAsc().orElse(null);
        res.setData("checklist", List.of(
                Map.of("code", "INVOICE_NUMBER", "label", "Numéro de facture séquentiel unique", "ok", true),
                Map.of("code", "ICE", "label", "ICE émetteur (15 chiffres)", "ok", p != null && p.getIce() != null && p.getIce().matches("\\d{15}")),
                Map.of("code", "IF", "label", "Identifiant fiscal émetteur", "ok", p != null && p.getIfTaxId() != null && !p.getIfTaxId().isBlank()),
                Map.of("code", "ADDRESS", "label", "Adresse complète émetteur", "ok", p != null && p.getAddressLine() != null),
                Map.of("code", "TVA", "label", "Détail HT / TVA / TTC", "ok", true),
                Map.of("code", "CURRENCY", "label", "Devise MAD", "ok", true),
                Map.of("code", "CREDIT_NOTE", "label", "Facture d'avoir supportée", "ok", true)
        ));
        res.setData("notes", List.of(
                "Module PFE : structure comptable marocaine (ICE/IF/TVA/numérotation).",
                "Non inclus : télétransmission e-facture DGI / signature électronique qualifiée.",
                "Remplacer l'ICE de démonstration avant production réelle."
        ));
        res.success("Morocco fiscal checklist");
        return res;
    }

    private ClinicFiscalProfile requireProfile() {
        return profileRepository.findFirstByActiveTrueOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException(
                        "No clinic fiscal profile configured. Seed V5 or POST /api/fiscal/profile"));
    }

    private static String buildSellerSnapshot(ClinicFiscalProfile p) {
        return String.format(
                "%s | ICE %s | IF %s | %s | %s, %s | TVA défaut %d%% | %s",
                p.getLegalName(),
                p.getIce(),
                p.getIfTaxId() != null ? p.getIfTaxId() : "—",
                p.getRc() != null ? p.getRc() : "—",
                p.getAddressLine(),
                p.getCity(),
                p.getDefaultTvaRate(),
                p.getLegalFooter() != null ? p.getLegalFooter() : ""
        );
    }

    private String resolveTenantId(User current, String explicitTenantId) {
        if (explicitTenantId != null && !explicitTenantId.isBlank()) {
            return explicitTenantId;
        }
        if (current != null && current.getTenantId() != null && !current.getTenantId().isBlank()) {
            return current.getTenantId();
        }
        return TenantScopedEntity.DEFAULT_TENANT_ID;
    }

    private static FiscalProfileDto toDto(ClinicFiscalProfile p) {
        return FiscalProfileDto.builder()
                .id(p.getId())
                .legalName(p.getLegalName())
                .tradeName(p.getTradeName())
                .ice(p.getIce())
                .ifTaxId(p.getIfTaxId())
                .rc(p.getRc())
                .patente(p.getPatente())
                .cnss(p.getCnss())
                .addressLine(p.getAddressLine())
                .city(p.getCity())
                .postalCode(p.getPostalCode())
                .country(p.getCountry())
                .phone(p.getPhone())
                .email(p.getEmail())
                .website(p.getWebsite())
                .capitalMad(p.getCapitalMad())
                .defaultTvaRate(p.getDefaultTvaRate())
                .invoicePrefix(p.getInvoicePrefix())
                .legalFooter(p.getLegalFooter())
                .bankRib(p.getBankRib())
                .bankName(p.getBankName())
                .currency(p.getCurrency())
                .active(p.isActive())
                .build();
    }
}
