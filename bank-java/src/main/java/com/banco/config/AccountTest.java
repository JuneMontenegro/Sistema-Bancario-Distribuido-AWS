package com.banco.config;

import com.banco.service.AccountService;
import java.math.BigDecimal;

public class AccountTest {

    public static void main(String[] args) throws Exception {

        AccountService service = new AccountService();

        String account = "2000000001";
        int userId = 2;

        BigDecimal initial = service.getBalance(account, userId);

        System.out.println("SALDO INICIAL: " + initial);

        BigDecimal deposited = service.deposit(
                account, userId, new BigDecimal("100.50"));
        System.out.println("CONSIGNACION EXITOSA: " + deposited);

        BigDecimal withdrawn = service.withdraw(
                account, userId, new BigDecimal("100.50"));
        System.out.println("RETIRO EXITOSO: " + withdrawn);

        try {
            service.withdraw(account, userId,
                    new BigDecimal("999999.99"));
            System.out.println("ERROR: se aceptó un retiro sin fondos");
        } catch (IllegalStateException e) {
            System.out.println("SALDO INSUFICIENTE: RECHAZADO CORRECTAMENTE");
        }

        testInvalidAmount(service, account, userId, "-10.00");
        testInvalidAmount(service, account, userId, "0.00");
        testInvalidAmount(service, account, userId, "10.123");

        BigDecimal finalBalance = service.getBalance(account, userId);

        System.out.println("SALDO FINAL: " + finalBalance);
        System.out.println("SALDO CONSERVADO: "
                + (initial.compareTo(finalBalance) == 0
                ? "SI" : "NO"));
    }

    private static void testInvalidAmount(
            AccountService service, String account,
            int userId, String amount) {

        try {
            service.deposit(account, userId, new BigDecimal(amount));
            System.out.println("ERROR: monto aceptado: " + amount);
        } catch (IllegalArgumentException e) {
            System.out.println("MONTO " + amount
                    + ": RECHAZADO CORRECTAMENTE");
        } catch (Exception e) {
            System.out.println("ERROR INESPERADO: " + e.getMessage());
        }
    }
}
