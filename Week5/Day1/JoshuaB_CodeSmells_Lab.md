Prompt: `List the code smells, ranked by impact. Do not rewrite yet.`
Response:

# Code smells, ranked by impact

I read `DBConnection`, `Main`, all the operations, and the models. I haven't run anything.

## High: correctness and money safety

1. **Transfer accepts zero or negative amounts.** [TransferOperation.java:52](src/com/banking/operations/TransferOperation.java#L52) only checks `balance < amount`. A transfer of `-500` passes the check and moves money from the receiver to the sender. Deposit and Withdraw both guard against this. Transfer doesn't.
2. **Random IDs for primary keys.** `Math.random() * 10000000` generates account numbers, transaction IDs and customer IDs. It is used in [CreateAccountOperation.java:31](src/com/banking/operations/CreateAccountOperation.java#L31), [CreateCustomerOperation.java:27](src/com/banking/operations/CreateCustomerOperation.java#L27), [BankOperationWithAccount.java:39](src/com/banking/operations/BankOperationWithAccount.java#L39) and [TransferOperation.java:64](src/com/banking/operations/TransferOperation.java#L64). Collisions will eventually cause insert failures. `Math.round` can also return 0. The empty `AccountNumberGenerator` suggests this was meant to be centralized. The database should assign the IDs with `AUTO_INCREMENT`.
3. **`deleteCustomer` runs the wrong SQL.** [DBConnection.java:238](src/com/banking/database/DBConnection.java#L238) deletes from `accounts WHERE account_number = ?`, not from `customers`. It would delete an account whose number matches the customer ID.
4. **`double` for money.** Balances and amounts are `double` throughout. This causes rounding drift, and the database column type should match. `BigDecimal` or `DECIMAL` fits better.
5. **No existence checks and no locking.**
   - `CreateAccountOperation` never checks that the customer exists, so it relies on a foreign key to fail.
   - Read-modify-write on balances has no `SELECT ... FOR UPDATE`, so concurrent sessions can lose updates.

## Medium: design and structure

6. **Operations mix input, logic and output.** Each class reads from `Scanner`, runs business rules and prints. Because operations hold input as mutable fields (`depositAmount`, `accountNumber`), the shared `static final` instances in `BankOperations` are stateful singletons. That isn't thread-safe. `CreateCustomerOperation` even nulls its fields afterward to compensate.
7. **Inconsistent error handling.** Deposit and Withdraw print a message and `return` for a non-positive amount. The other failures throw exceptions. The "failed" operation then still reaches `conn.commit()` in `Main`.
8. **Unhandled input exceptions.** `getInput` calls `nextLong` and `nextDouble` outside any try block, so bad input throws `InputMismatchException` and crashes the app. `Main` only handles that exception for the menu choice.
9. **New DB connection for every menu action.** [Main.java:79](src/com/banking/Main.java#L79) re-reads `db.cfg` and reconnects each time. `Main.main` also holds the menu text, the switch and the loop, so it does too much.
10. **`DBConnection` is a mixed-concern class.** It handles connection setup, transactions and three entities' CRUD. The Javadoc is stale ("in-memory lists"). `deleteAccount`, `deleteTransaction`, `queryAll*` and `queryTransaction` look unused. `DBConnection` also hard-codes the config path.

## Low: smaller issues

11. **Public mutable fields in `Account`, `Transaction` and `Customer`.** They use snake_case names (`account_number`, `customer_id`) and have no encapsulation. Anything can change `balance` directly.
12. **Inconsistent transaction sign convention.**
    - Transfer records `-amount` for the sender.
    - Withdraw records a positive `withdrawAmount` with type `WITHDRAWAL`.
    - Anything that reads the history has to know both conventions.
13. **Magic values.**
    - `"Current"` and `"Savings"` are strings in the DB layer.
    - `boolean accountType` for "current vs. savings" is cryptic.
    - `transactionFromRow` hand-maps the enum, where `TransactionType.valueOf` would do.
14. **Dead and placeholder code.** `InputUtility` and `AccountNumberGenerator` are empty classes. `BankOperations` is a constants holder that only exists to feed `Main`'s switch.
15. **Naming and style.**
    - `execute_inner` uses snake_case.
    - "reciever" is misspelled in prompts and messages.
    - `SELECT *` and `INSERT INTO t VALUES (...)` depend on column order.
    - Stray semicolons sit inside SQL strings.
    - Hand-generated `hashCode` and `equals` appear on mutable entities.

## Suggested order when you're ready to rewrite

Fix 1 and 3 first, since they are small and outright bugs. Then 2 and 4, which need a schema change. Then 6 to 9 as one refactor that separates input, logic and output.

I haven't looked at the tests, the remaining operations (CheckBalance, ViewCustomerDetails, ViewTransactionHistory), or the exceptions. Tell me if you want those included.