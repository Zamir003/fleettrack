package com.devlab.fleettrack.specification;

import com.devlab.fleettrack.dto.request.DriverFilter;
import com.devlab.fleettrack.entity.Driver;
import com.devlab.fleettrack.entity.enums.DriverStatus;
import com.devlab.fleettrack.entity.enums.LicenseCategory;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class DriverSpecification {

    private static final String FIRST_NAME = "firstName";
    private static final String LAST_NAME = "lastName";
    private static final String EMAIL = "email";
    private static final String LICENSE_NUMBER = "licenseNumber";
    private static final String LICENSE_CATEGORY = "licenseCategory";
    private static final String LICENSE_EXPIRY_DATE = "licenseExpiryDate";
    private static final String STATUS = "status";

    private static final char LIKE_ESCAPE = '\\';

    private DriverSpecification() {
    }

    public static Specification<Driver> fromFilter(DriverFilter filter) {
        List<Specification<Driver>> specs = new ArrayList<>();

        if (filter.status() != null) {
            specs.add(hasStatus(filter.status()));
        }
        if (filter.licenseCategory() != null) {
            specs.add(hasLicenseCategory(filter.licenseCategory()));
        }
        if (filter.search() != null && !filter.search().isBlank()) {
            specs.add(matchesSearch(filter.search()));
        }
        if (filter.licenseExpiresBefore() != null) {
            specs.add(licenseExpiresBefore(filter.licenseExpiresBefore()));
        }

        // Siyahı boşdursa allOf heç bir şərt qoymur, yəni bütün sürücülər qaytarılır
        return Specification.allOf(specs);
    }

    public static Specification<Driver> hasStatus(DriverStatus status) {
        return (root, query, cb) -> cb.equal(root.get(STATUS), status);
    }

    public static Specification<Driver> hasLicenseCategory(LicenseCategory category) {
        return (root, query, cb) -> cb.equal(root.get(LICENSE_CATEGORY), category);
    }

    public static Specification<Driver> licenseExpiresBefore(LocalDate date) {
        return (root, query, cb) -> cb.lessThan(root.get(LICENSE_EXPIRY_DATE), date);
    }

    // Ad, soyad, "ad soyad", email və lisenziya nömrəsində hissəvi, böyük-kiçik hərfə həssas olmayan axtarış
    public static Specification<Driver> matchesSearch(String search) {
        String pattern = "%" + escapeLike(search.trim().toLowerCase(Locale.ROOT)) + "%";

        return (root, query, cb) -> {
            Expression<String> fullName = cb.concat(cb.concat(root.get(FIRST_NAME), " "), root.get(LAST_NAME));

            return cb.or(
                    cb.like(cb.lower(root.get(FIRST_NAME)), pattern, LIKE_ESCAPE),
                    cb.like(cb.lower(root.get(LAST_NAME)), pattern, LIKE_ESCAPE),
                    cb.like(cb.lower(fullName), pattern, LIKE_ESCAPE),
                    cb.like(cb.lower(root.get(EMAIL)), pattern, LIKE_ESCAPE),
                    cb.like(cb.lower(root.get(LICENSE_NUMBER)), pattern, LIKE_ESCAPE)
            );
        };
    }

    // İstifadəçinin yazdığı "%" və "_" LIKE-da xüsusi simvol kimi yox, adi simvol kimi axtarılsın
    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
