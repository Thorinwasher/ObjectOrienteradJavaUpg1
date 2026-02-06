package hjagun5;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Stores and handles customer data
 *
 * @author Hjalmar Gunnarsson (hjagun-5)
 */
public class Customer {
    private final String personalNumber;
    private String name;
    private String surname;
    /*
     * Note: as the other design requirements seems to directly link an account to a customer,
     * this choice is made. Keeping accounts in BankLogic makes more sense if multiple customers
     * can share the same account.
     */
    private final List<Account> accounts = new ArrayList<>();

    /**
     * Instantiate a new customer instance
     * @param personalNumber A unique identifier for the customer (YYMMDDNNNN)
     * @param firstName A name of the customer
     * @param surname A surname of the customer
     */
    public Customer(String personalNumber, String firstName, String surname) {
        this.personalNumber = personalNumber;
        this.name = Objects.requireNonNull(firstName);
        this.surname = Objects.requireNonNull(surname);
    }

    /**
     * Change the name of this customer. Null or empty names does not change the respective name
     * @param name A new name of the customer
     * @param surname A new surname of the customer
     * @return true if the name changed, otherwise false
     */
    public boolean changeName(String name, String surname) {
        boolean changed = false;
        if (name != null && !name.isEmpty()) {
            changed = !this.name.equals(name);
            this.name = name;
        }
        if (surname != null && !surname.isEmpty()) {
            changed |= !this.surname.equals(surname);
            this.surname = surname;
        }
        return changed;
    }

    /**
     * @return The name of the customer
     */
    public String getName() {
        return name;
    }

    /**
     * @return The surname of the customer
     */
    public String getSurname() {
        return surname;
    }

    /**
     * @return The name and surname of the customer, separated with a space character
     */
    public String getFullName() {
        return name + " " + surname;
    }

    /**
     * @return The customers personal id
     */
    public String getPersonalId() {
        return this.personalNumber;
    }

    /**
     * @param accountId An account id
     * @return An account, or null if none were found
     */
    public Account getAccount(int accountId) {
        return accounts.stream()
                .filter(account -> account.getId() == accountId)
                .findFirst()
                .orElse(null);
    }

    /**
     * @return An unmodifiable view of all accounts
     */
    public List<Account> getAllAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    /**
     * Add an account to this customer. Should only be accessed from BankLogic, as account id might otherwise have a duplicate
     * @param type The type of account to add
     * @param accountId An account id
     * @return True if an account were created, otherwise false
     */
    public boolean addAccount(Account.AccountType type, int accountId) {
        if (accounts.stream().anyMatch(account -> account.getId() == accountId)) {
            return false;
        }
        accounts.add(new Account(accountId, type));
        return true;
    }

    /**
     * @param accountId An id of the account to remove
     * @return True if the account were removed, false otherwise
     */
    public boolean removeAccount(int accountId) {
        return accounts.removeIf(account -> account.getId() == accountId);
    }

    /**
     * @return String representation with all data needed for debugging
     */
    @Override
    public String toString() {
        return String.format("Customer{personalNumber=%s,name=%s,accounts=%s}", personalNumber, getFullName(), accounts);
    }

    /**
     * @return String representation of this account
     */
    public String displayString() {
        return String.format("%s %s %s", personalNumber, name, surname);
    }
}
