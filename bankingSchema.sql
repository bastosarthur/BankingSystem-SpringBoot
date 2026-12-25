create type account_type as enum ('PERSON', 'BUSINESS', 'BANK_REVENUE_ACCOUNT', 'EXTERNAL_INVESTMENT_ACCOUNT');

create type account_status as enum ('ACTIVE', 'FROZEN', 'CLOSED');

create type transaction_type as enum ('DEPOSIT', 'WITHDRAW', 'TRANSFER', 'PAYMENT_REQUEST', 'OVERNIGHT_INVESTMENT', 'OVERNIGHT_PROFIT', 'REIMBURSEMENT', 'API_FEE', 'INVESTMENT_PROFIT_SIMULATOR', 'OVERNIGHT_REDEMPTION', 'CARD_PAYMENT');

create type payment_method as enum ('PIX', 'BOLETO', 'CARD');

create type transaction_status as enum ('PENDING', 'APPROVED', 'EXPIRED', 'CANCELED', 'FAILED');

create type attempt_result as enum ('SUCCESS', 'FAILED', 'PENDING');

create type failure_reason as enum ('INSUFFICIENT_BALANCE', 'ACCOUNT_FROZEN', 'INTERNAL_SERVER_ERROR', 'ACCOUNT_TERMINATED', 'RECIPIENT_ACCOUNT_NOT_FOUND', 'SENDER_ACCOUNT_NOT_FOUND', 'CANCELED', 'DUPLICATED', 'PAYMENT_REQUEST_NOT_FOUND', 'EXPIRED_PAYMENT_REQUEST', 'INVALID_PAYMENT_REQUEST_STATUS', 'TRANSACTION_NOT_FOUND', 'INVALID_TRANSACTION_STATUS', 'NOT_AUTHORIZED');

create type payment_request_status as enum ('PENDING', 'PAID', 'EXPIRED', 'CANCELED');

create table if not exists accounts
(
    account_number bigint generated always as identity (start with 10000000)
        constraint pk_accounts
            primary key,
    cpf            varchar(11)
        constraint unique_cpf
            unique,
    cnpj           varchar(14)
        constraint unique_cnpj
            unique,
    name           varchar(255)                                    not null,
    email          varchar(255)                                    not null
        constraint unique_email
            unique,
    phone          varchar(11)                                     not null
        constraint unique_phone
            unique,
    balance        numeric(15, 2) default 0                        not null
        constraint valid_balance
            check (balance >= (0)::numeric),
    card_number    varchar(16)
        constraint unique_card_number
            unique,
    type           account_type                                    not null,
    status         account_status default 'ACTIVE'::account_status not null,
    created_at     timestamp      default CURRENT_TIMESTAMP        not null,
    frozen_at      timestamp,
    closed_at      timestamp,
    constraint valid_document_type
        check (((type = 'PERSON'::account_type) AND (cpf IS NOT NULL) AND (cnpj IS NULL)) OR
               ((type = 'BUSINESS'::account_type) AND (cnpj IS NOT NULL) AND (cpf IS NULL)) OR ((type = ANY
                                                                                                 (ARRAY ['BANK_REVENUE_ACCOUNT'::account_type, 'EXTERNAL_INVESTMENT_ACCOUNT'::account_type])) AND
                                                                                                (cpf IS NULL) AND
                                                                                                (cnpj IS NULL))),
    constraint valid_account_status
        check (((status = 'ACTIVE'::account_status) AND (frozen_at IS NULL) AND (closed_at IS NULL)) OR
               ((status = 'FROZEN'::account_status) AND (frozen_at IS NOT NULL)) OR
               ((status = 'CLOSED'::account_status) AND (closed_at IS NOT NULL)))
);

create table if not exists account_credentials
(
    account    bigint                              not null
        constraint pk_credentials
            primary key
        constraint fk_accounts
            references accounts,
    password   varchar(60)                         not null
        constraint password_hash_length
            check (char_length((password)::text) = 60),
    updated_at timestamp default CURRENT_TIMESTAMP not null
);

create table if not exists transactions
(
    id                 bigint generated always as identity (start with 100000000000)
        constraint pk_transactions
            primary key,
    type               transaction_type                                         not null,
    sender_account     bigint
        constraint fk_sender
            references accounts,
    recipient_account  bigint
        constraint fk_recipient
            references accounts,
    pay_request_id     bigint
        constraint unique_payment_request
            unique,
    amount             numeric(15, 2)                                           not null
        constraint valid_amount
            check (amount > (0)::numeric),
    status             transaction_status default 'PENDING'::transaction_status not null,
    created_at         timestamp          default CURRENT_TIMESTAMP             not null,
    completed_at       timestamp,
    payment_method     payment_method,
    card_number        varchar(16),
    external_reference uuid
        constraint unique_tx_external_reference
            unique,
    constraint valid_payment_method
        check (((type = 'DEPOSIT'::transaction_type) AND (payment_method IS NULL)) OR
               ((type = 'WITHDRAW'::transaction_type) AND (payment_method IS NULL)) OR
               ((type = 'TRANSFER'::transaction_type) AND (payment_method IS NULL)) OR
               ((type = 'PAYMENT_REQUEST'::transaction_type) AND (payment_method IS NOT NULL)) OR ((type = ANY
                                                                                                    (ARRAY ['API_FEE'::transaction_type, 'OVERNIGHT_PROFIT'::transaction_type, 'OVERNIGHT_INVESTMENT'::transaction_type, 'REIMBURSEMENT'::transaction_type, 'INVESTMENT_PROFIT_SIMULATOR'::transaction_type, 'OVERNIGHT_REDEMPTION'::transaction_type])) AND
                                                                                                   (payment_method IS NULL)) OR
               ((type = 'CARD_PAYMENT'::transaction_type) AND (payment_method = 'CARD'::payment_method)))
);

alter table transactions
    add constraint validate_transactions
        check (((type = 'DEPOSIT'::transaction_type) AND (sender_account IS NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'WITHDRAW'::transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NULL)) OR
               ((type = 'TRANSFER'::transaction_type) AND (status = 'APPROVED'::transaction_status) AND
                (sender_account IS NOT NULL) AND (recipient_account IS NOT NULL)) OR
               ((type = 'TRANSFER'::transaction_type) AND (status = 'FAILED'::transaction_status) AND
                (sender_account IS NOT NULL)) OR
               ((type = 'PAYMENT_REQUEST'::transaction_type) AND (status <> 'APPROVED'::transaction_status) AND
                (recipient_account IS NOT NULL) AND (external_reference IS NOT NULL)) OR
               ((type = 'PAYMENT_REQUEST'::transaction_type) AND (status = 'APPROVED'::transaction_status) AND
                (sender_account IS NOT NULL) AND (recipient_account IS NOT NULL) AND
                (external_reference IS NOT NULL)) OR
               ((type = 'API_FEE'::transaction_type) AND (sender_account IS NOT NULL) AND (recipient_account = 5000) AND
                (amount = 0.50)) OR ((type = 'OVERNIGHT_PROFIT'::transaction_type) AND (sender_account = 6000) AND
                                     (recipient_account = 5000)) OR
               ((type = 'OVERNIGHT_INVESTMENT'::transaction_type) AND (sender_account IS NULL) AND
                (recipient_account = 6000)) OR
               ((type = 'INVESTMENT_PROFIT_SIMULATOR'::transaction_type) AND (sender_account = 6000) AND
                (recipient_account = 6000)) OR
               ((type = 'OVERNIGHT_REDEMPTION'::transaction_type) AND (sender_account = 6000) AND
                (recipient_account IS NULL)) OR
               ((type = 'CARD_PAYMENT'::transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL) AND (external_reference IS NOT NULL))) not valid;

create table if not exists audit_logs
(
    log_id             bigint generated always as identity (start with 100000000000)
        constraint pk_log
            primary key,
    transaction_id     bigint
        constraint fk_transaction
            references transactions,
    payment_request_id bigint,
    external_reference uuid,
    sender_account     varchar(255),
    recipient_account  varchar(255),
    amount             numeric(15, 2)
        constraint valid_amount
            check (amount >= (0)::numeric),
    type               transaction_type                    not null,
    result             attempt_result                      not null,
    failure_reason     failure_reason,
    date_time          timestamp default CURRENT_TIMESTAMP not null,
    card_number        varchar(16),
    constraint valid_transaction_result
        check (((result = 'SUCCESS'::attempt_result) AND (failure_reason IS NULL)) OR
               ((result = 'FAILED'::attempt_result) AND (failure_reason IS NOT NULL)) OR
               ((type = 'PAYMENT_REQUEST'::transaction_type) AND (result = 'PENDING'::attempt_result) AND
                (failure_reason IS NULL)))
);

create table if not exists payment_requests
(
    id                 bigint generated always as identity (start with 10000000000000000)
        constraint pk_pay_request
            primary key,
    transaction_id     bigint                                                                  not null
        constraint fk_pay_request_transaction
            references transactions,
    sender_account     bigint
        constraint fk_sender
            references accounts,
    recipient_account  bigint                                                                  not null
        constraint fk_recipient
            references accounts,
    external_reference uuid                                                                    not null
        constraint unique_external_reference
            unique,
    payment_method     payment_method                                                          not null,
    payment_code       varchar(255)                                                            not null
        constraint unique_payment_code
            unique,
    amount             numeric(15, 2)                                                          not null
        constraint valid_amount
            check (amount > (0)::numeric),
    status             payment_request_status default 'PENDING'::payment_request_status        not null,
    created_at         timestamp              default CURRENT_TIMESTAMP                        not null,
    expires_at         timestamp              default (CURRENT_TIMESTAMP + '3 days'::interval) not null,
    completed_at       timestamp
);

alter table transactions
    add constraint fk_pay_request
        foreign key (pay_request_id) references payment_requests;

create table if not exists financial_ledger
(
    entry_id          bigint generated always as identity (start with 100000000000)
        constraint pk_financial_ledger
            primary key,
    transaction_id    bigint                              not null
        constraint unique_ledger_transaction
            unique
        constraint fk_ledger_transaction
            references transactions,
    type              transaction_type                    not null,
    sender_account    bigint
        constraint fk_ledger_sender
            references accounts,
    recipient_account bigint
        constraint fk_ledger_recipient
            references accounts,
    amount            numeric(15, 2)                      not null
        constraint valid_ledger_amount
            check (amount > (0)::numeric),
    date_time         timestamp default CURRENT_TIMESTAMP not null,
    constraint valid_ledger_parties
        check (((type = 'DEPOSIT'::transaction_type) AND (sender_account IS NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'WITHDRAW'::transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NULL)) OR
               ((type = 'TRANSFER'::transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'PAYMENT_REQUEST'::transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'API_FEE'::transaction_type) AND (sender_account IS NOT NULL) AND (recipient_account = 5000) AND
                (amount = 0.50)) OR ((type = 'OVERNIGHT_PROFIT'::transaction_type) AND (sender_account = 6000) AND
                                     (recipient_account = 5000)) OR
               ((type = 'OVERNIGHT_INVESTMENT'::transaction_type) AND (sender_account IS NULL) AND
                (recipient_account = 6000)) OR
               ((type = 'REIMBURSEMENT'::transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'OVERNIGHT_REDEMPTION'::transaction_type) AND (sender_account = 6000) AND
                (recipient_account IS NULL)) OR
               ((type = 'CARD_PAYMENT'::transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL)))
);

create table if not exists bank_treasury
(
    id                   bigint         default 1                 not null
        primary key
        constraint single_treasury_row
            check (id = 1),
    liquid_reserve       numeric(15, 2) default 0                 not null,
    overnight_investment numeric(15, 2) default 0                 not null,
    updated_at           timestamp      default CURRENT_TIMESTAMP not null,
    constraint valid_treasury_balances
        check ((liquid_reserve >= (0)::numeric) AND (overnight_investment >= (0)::numeric))
);

