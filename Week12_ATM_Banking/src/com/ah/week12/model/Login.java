
package com.ah.week12.model;

public class Login {

    private String acctNo;
    private String pin;

    public Login(String acctNo, String pin) {
        setAcctNo(acctNo);
        setPin(pin);
    }

    public String getAcctNo() {
        return acctNo;
    }

    public void setAcctNo(String acctNo) {
        if (acctNo == null || acctNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty.");
        }

        this.acctNo = acctNo.trim();
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must contain exactly 4 digits.");
        }

        this.pin = pin;
    }
}
