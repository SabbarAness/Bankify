
# Bankify - E-Banking

Distributed online banking application (Java RMI + PostgreSQL + Swing).

## Requirements
- JDK 21 or newer
- PostgreSQL, with a database named `bankify`
- NetBeans with Maven

## Database setup
1. Create the database `bankify` in pgAdmin.
2. Run `schema.sql` inside it.
3. Copy `db.properties.example` to `db.properties` (same folder) and set your PostgreSQL password.
   `db.properties` is not committed to Git.

## Running the application
1. Start the server first: run `com.mycompany.bankify.server.ServerMain`.
   It should print "Bankify RMI Server is running on port 1099".
2. Then start the client: run `com.mycompany.bankify.client.ClientMain`.

## Features
- Open an account (random 14-digit account number, password)
- Log in
- View balance and statement
- Deposit and withdraw
- Transfer between accounts (atomic SQL transaction)
- Exchange rates (EUR, DZD, USD) and currency converter
- Loan request with the age and 30% salary rules
