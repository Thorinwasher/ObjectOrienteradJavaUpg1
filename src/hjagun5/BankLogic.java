package hjagun5;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;


/**
 * Handles customers and their accounts
 *
 * @author Hjalmar Gunnarsson (hjagun-5)
 */
public class BankLogic {
    private static final Account.DisplayField[] ACCOUNT_DISPLAY_INTEREST_RATE = new Account.DisplayField[] {
            Account.DisplayField.ID, Account.DisplayField.BALANCE, Account.DisplayField.ACCOUNT_TYPE, Account.DisplayField.INTEREST_RATE
    };
    private static final Account.DisplayField[] ACCOUNT_DISPLAY_INTEREST = new Account.DisplayField[] {
            Account.DisplayField.ID, Account.DisplayField.BALANCE, Account.DisplayField.ACCOUNT_TYPE, Account.DisplayField.INTEREST
    };
    /**
     * Map of with personal ids as keys and customers as values
     */
    private Map<String, Customer> customers = new LinkedHashMap<>();
    private Map<Long, Account> accounts = new LinkedHashMap<>();
    /**
     * Every account id has to be unique within this bank instance
     */
    private int accountIdCounter = 1000;
    private DisplayFormat displayFormat = new DisplayFormat(Locale.of("SV", "SE"));

    /**
     * @return A list with string representations of every customer stored in this bank
     */
    public List<String> getAllCustomers() {
        return customers.values().stream()
                .map(Customer::displayString)
                .toList();
    }

    /**
     * Create a new customer with no accounts assigned to it
     * @param name A name
     * @param surname A surname
     * @param personalNumber A personal number
     * @return True if a customer was created with the given parameters
     */
    public boolean createCustomer(String name, String surname, String personalNumber) {
        if (customers.containsKey(personalNumber)) {
            return false;
        }
        customers.put(personalNumber, new Customer(personalNumber, name, surname));
        return true;
    }

    /**
     * Get a list with customer data, the initial element is customer full name and id,
     * remaining elements are string representations of each of this customers account
     * @param personalNumber The customers personal number
     * @return A list with customer data
     */
    public List<String> getCustomer(String personalNumber) {
        Customer customer = customers.get(personalNumber);
        if (customer == null) {
            return null;
        }
        Stream.Builder<String> outputBuilder = Stream.builder();
        outputBuilder.add(customer.displayString());
        customer.getAllAccounts()
                .stream()
                .map(account -> account.displayString(displayFormat, ACCOUNT_DISPLAY_INTEREST_RATE))
                .forEach(outputBuilder);
        return outputBuilder.build().toList();
    }

    /**
     * Change the customer name. Null or empty names does not change the respective name
     * @param name A new name
     * @param surname A new surname
     * @param personalNumber The personal number for customer to change
     * @return True if the name changed in any way, otherwise false
     */
    public boolean changeCustomerName(String name, String surname, String personalNumber){
        Customer customer = customers.get(personalNumber);
        if (customer == null) {
            return false;
        }
        return customer.changeName(name, surname);
    }

    /**
     * Create a new account for the customer
     * @param personalNumber The personal number of the customer
     * @return The account id if a new account was created, otherwise -1
     */
    public int createSavingsAccount(String personalNumber) {
        Customer customer = customers.get(personalNumber);
        if (customer == null) {
            return -1;
        }
        return customer.addAccount(Account.AccountType.SAVINGS_ACCOUNT, ++accountIdCounter)
                ? accountIdCounter : -1;
    }

    /**
     * @param personalNumber The personal number of the customer
     * @param accountId The personal number of the account
     * @return a string representation of an account linked to a customer
     */
    public String getAccount(String personalNumber, int accountId) {
        Account account = findAccount(personalNumber, accountId);
        if (account == null) {
            return null;
        }
        return account.displayString(displayFormat, ACCOUNT_DISPLAY_INTEREST_RATE);
    }

    /**
     * Deposit to the account balance of the specified account. Negative values or zeros are not allowed
     * @param personalNumber The personal number for customer linked to account
     * @param accountId The account id
     * @param amount The amount to deposit
     * @return True id money was deposited, otherwise false
     */
    public boolean deposit(String personalNumber, int accountId, int amount) {
        Account account = findAccount(personalNumber, accountId);
        if (account == null) {
            return false;
        }
        return account.deposit(BigDecimal.valueOf(amount));
    }

    /**
     * Withdraw money from the account balance of the specified account. Negative values or zeros are not allowed,
     * the account balance has to be greater or equal to the amount to withdraw.
     * @param personalNumber Personal id for customer
     * @param accountId The account id for account to withdraw
     * @param amount The amount to withdraw
     * @return True if anything was withdraw
     */
    public boolean withdraw(String personalNumber, int accountId, int amount) {
        Account account = findAccount(personalNumber, accountId);
        if (account == null) {
            return false;
        }
        return account.withdraw(BigDecimal.valueOf(amount));
    }

    /**
     * Close an account, and show a string representation of it
     * @param personalNumber The personal number of a customer
     * @param accountId The account id od the account to close
     * @return A string representation of the closed account if closed, otherwise null
     */
    public String closeAccount(String personalNumber, int accountId) {
        Customer customer = customers.get(personalNumber);
        if (customer == null) {
            return null;
        }
        Account account = customer.getAccount(accountId);
        if (account == null) {
            return null;
        }
        if (!customer.removeAccount(accountId)) {
            return null;
        }
        return account.displayString(displayFormat, ACCOUNT_DISPLAY_INTEREST);
    }

    /**
     * Delete a customer from this bank, and show a list of string representations of the customers data, see {@link #getCustomer(String)}.
     *
     * @param personalNumber Personal id of customer
     * @return A representation of the customer data if deleted, or else null
     */
    public List<String> deleteCustomer(String personalNumber){
        Customer customer = customers.remove(personalNumber);
        if (customer == null) {
            return null;
        }
        Stream.Builder<String> output = Stream.builder();
        output.add(customer.displayString());
        customer.getAllAccounts()
                .stream()
                .map(account -> account.displayString(displayFormat, ACCOUNT_DISPLAY_INTEREST))
                .forEach(output);
        return output.build().toList();
    }

    /**
     *
     * @param personalNumber The personal id of the customer owning the account
     * @param accountId The account id
     * @return An account with given id and customer owner, or else null
     */
    private Account findAccount(String personalNumber, int accountId) {
        Customer customer = customers.get(personalNumber);
        if (customer == null) {
            return null;
        }
        return customer.getAccount(accountId);
    }


}
