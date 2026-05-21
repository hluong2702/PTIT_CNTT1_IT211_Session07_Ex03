package org.example.ptit_cntt1_it211_session07_ex3.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.example.ptit_cntt1_it211_session07_ex3.annotation.OtpValidationException;
import org.example.ptit_cntt1_it211_session07_ex3.annotation.RequiresOTP;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;


@Aspect
@Component
public class OtpSecurityAspect {

    @Pointcut("@annotation(org.example.ptit_cntt1_it211_session07_ex3.annotation.RequiresOTP)")
    public void otpProtectedMethods() {
    }

    @Before("otpProtectedMethods()")
    public void validateOtp(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresOTP annotation = method.getAnnotation(RequiresOTP.class);

        String otpValue = extractOtpFromArgs(joinPoint, method);

        if (otpValue == null || otpValue.isBlank()) {
            throw new OtpValidationException(
                    "Thất bại: OTP không được để trống",
                    OtpValidationException.OtpErrorType.MISSING
            );
        }

        if (!verifyOtp(otpValue)) {
            String failMsg = annotation.failMessage().isBlank()
                    ? "Thất bại: OTP không hợp lệ"
                    : annotation.failMessage();

            throw new OtpValidationException(failMsg, OtpValidationException.OtpErrorType.INVALID);
        }

        logSecurityEvent(method.getName(), "OTP xác thực thành công");
    }

    private String extractOtpFromArgs(JoinPoint joinPoint, Method method) {
        Parameter[] parameters = method.getParameters();
        Object[] args = joinPoint.getArgs();

        for (int i = 0; i < parameters.length; i++) {
            if ("otp".equalsIgnoreCase(parameters[i].getName())) {
                return args[i] != null ? args[i].toString() : null;
            }
        }

        throw new OtpValidationException(
                "Cấu hình lỗi: Method @RequiresOTP phải có tham số tên 'otp'",
                OtpValidationException.OtpErrorType.MISSING
        );
    }

    private boolean verifyOtp(String otp) {
        return "".equals(otp) && otp.matches("\\d{6}");
    }

    private void logSecurityEvent(String methodName, String message) {
        System.out.printf("[OTP-SECURITY] Method: %-20s | %s%n", methodName, message);
    }
}
