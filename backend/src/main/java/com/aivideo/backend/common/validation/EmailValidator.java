package com.aivideo.backend.common.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Set;
import java.util.regex.Pattern;

// Nếu IDE vẫn báo lỗi sau khi sửa file ValidEmail, hãy bỏ comment dòng import dưới đây:
// import com.aivideo.backend.common.validation.ValidEmail;

public class EmailValidator implements ConstraintValidator<ValidEmail, String> {

    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$";
    private static final Pattern PATTERN = Pattern.compile(EMAIL_REGEX);

    private static final Set<String> ALLOWED_DOMAINS = Set.of(
            "gmail.com",
            "outlook.com",
            "hotmail.com",
            "yahoo.com",
            "icloud.com",
            "proton.me",
            "protonmail.com"
    );

    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        if (email == null || email.isBlank()) {
            return false;
        }

        if (!PATTERN.matcher(email).matches()) {
            return false;
        }

        String domain = email.substring(email.indexOf("@") + 1).toLowerCase();
        return ALLOWED_DOMAINS.contains(domain);
    }
}