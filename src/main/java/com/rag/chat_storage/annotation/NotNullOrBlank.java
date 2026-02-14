package com.rag.chat_storage.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = NotNullOrBlankValidator.class)
public @interface NotNullOrBlank {

    String message() default "Field cannot be null or blank";  // Custom message

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

