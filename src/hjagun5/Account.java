package hjagun5;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

/**
 * An account to store and handle cash processes
 *
 * @author Hjalmar Gunnarsson (hjagun-5)
 */
public class Account {
    private final int id;
    private BigDecimal interestRate;
    private BigDecimal balance = BigDecimal.ZERO;
    private AccountType accountType;


    /**
     * Instantiate a new account instance with given id and acocunt type
     * @param id An account id
     * @param accountType An account type
     */
    public Account(int id, AccountType accountType) {
        this.id = id;
        this.accountType = Objects.requireNonNull(accountType);
        this.interestRate = accountType.defaultInterestRate;
    }

    /**
     * Deposit cash to this account. Negative values or zeros are not allowed
     * @param amount The amount to deposit
     * @return True if cash was deposited, otherwise false
     */
    public boolean deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        this.balance = this.balance.add(amount);
        return true;
    }

    /**
     * Withdraw cash from this account. Negative values or zeros are not allowed, amount has to be lesser or equal to balance
     * @param amount The amount to withdraw
     * @return True if the cash was deposited, otherwise false
     */
    public boolean withdraw(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0 || balance.compareTo(amount) < 0) {
            return false;
        }
        this.balance = this.balance.subtract(amount);
        return true;
    }

    /**
     * @return The interest yield for this account with this accounts interest rate
     */
    public BigDecimal calculateInterest() {
        return balance.multiply(interestRate);
    }

    /**
     * @return This accounts id
     */
    public int getId() {
        return id;
    }

    /**
     * @return The type of this account
     */
    public AccountType getAccountType() {
        return accountType;
    }

    /**
     * Java method used usually for debug purposes
     * @return A string representation
     */
    @Override
    public String toString() {
        return String.format("Account{id=%s, balance=%s, accountType=%s, interestRate=%s%%}", id, balance.toPlainString(), accountType.name().toLowerCase(Locale.ROOT), interestRate.toPlainString());
    }

    /**
     * Create a display string of this account
     * @param displayFormat A display format
     * @param displays A list of things to display
     * @return A string representation of this account, ordered according to the displays array with the display format delimiter as delimiter
     */
    public String displayString(DisplayFormat displayFormat, DisplayField... displays) {
        return Arrays.stream(displays)
                .map(displayField -> displayField.display(this, displayFormat))
                .collect(Collectors.joining(displayFormat.delimiter()));
    }

    /**
     * @return The balance of this account
     */
    public BigDecimal getBalance() {
        return balance;
    }

    /**
     * @return The interest rate of this account
     */
    public BigDecimal getInterestRate() {
        return interestRate;
    }

    /**
     * Placeholder enumeration for account types (there's only one)
     *
     * @author Hjalmar Gunnarsson (hjagun-5)
     */
    public enum AccountType {
        SAVINGS_ACCOUNT("Sparkonto", BigDecimal.valueOf(24, 3));


        private final String displayName;
        private final BigDecimal defaultInterestRate;

        AccountType(String displayName, BigDecimal defaultInterestRate) {
            this.displayName = displayName;
            this.defaultInterestRate = defaultInterestRate;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * Utility class for showing the display for an account
     */
    public enum DisplayField {
        ID((account, displayFormat) -> String.valueOf(account.getId())),
        BALANCE((account, displayFormat) -> displayFormat.currencyFormat().format(account.getBalance())),
        ACCOUNT_TYPE((account, displayFormat) -> account.getAccountType().getDisplayName()),
        INTEREST_RATE((account, displayFormat) -> displayFormat.percentFormat().format(account.getInterestRate())),
        INTEREST((account, displayFormat) -> displayFormat.currencyFormat().format(account.calculateInterest()));

        private BiFunction<Account, DisplayFormat, String> displayValue;

        DisplayField(BiFunction<Account, DisplayFormat, String> displayValue) {
            this.displayValue = displayValue;
        }

        /**
         * @param account The account to display
         * @param format A display format
         * @return a string representation of this display type with the given account
         */
        public String display(Account account, DisplayFormat format) {
            return displayValue.apply(account, format);
        }
    }

}
