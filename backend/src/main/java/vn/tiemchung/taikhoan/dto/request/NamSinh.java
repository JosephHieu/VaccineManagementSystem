package vn.tiemchung.taikhoan.dto.request;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.Year;

/** Từ 1900 đến năm hiện tại; bỏ trống được. Viết riêng vì {@code @Max} chỉ nhận hằng số. */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NamSinh.KiemTra.class)
@interface NamSinh {

    String message() default QuyTac.LOI_NAM_SINH;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class KiemTra implements ConstraintValidator<NamSinh, Integer> {

        @Override
        public boolean isValid(Integer nam, ConstraintValidatorContext context) {
            return nam == null || (nam >= 1900 && nam <= Year.now().getValue());
        }
    }
}
