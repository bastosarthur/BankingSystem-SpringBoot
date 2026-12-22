create type account_type as enum ('PERSON', 'BUSINESS', 'BANK_REVENUE_ACCOUNT', 'EXTERNAL_INVESTMENT_ACCOUNT');

alter type account_type owner to postgres;

create type account_status as enum ('ACTIVE', 'FROZEN', 'CLOSED');

alter type account_status owner to postgres;

create type transaction_type as enum ('DEPOSIT', 'WITHDRAW', 'TRANSFER', 'PAYMENT_REQUEST', 'OVERNIGHT_INVESTMENT', 'OVERNIGHT_PROFIT', 'REIMBURSEMENT', 'API_FEE', 'INVESTMENT_PROFIT_SIMULATOR', 'OVERNIGHT_REDEMPTION', 'CARD_PAYMENT');

alter type transaction_type owner to postgres;

create type payment_method as enum ('PIX', 'BOLETO', 'CARD');

alter type payment_method owner to postgres;

create type transaction_status as enum ('PENDING', 'APPROVED', 'EXPIRED', 'CANCELED', 'FAILED');

alter type transaction_status owner to postgres;

create type attempt_result as enum ('SUCCESS', 'FAILED', 'PENDING');

alter type attempt_result owner to postgres;

create type failure_reason as enum ('INSUFFICIENT_BALANCE', 'ACCOUNT_FROZEN', 'INTERNAL_SERVER_ERROR', 'ACCOUNT_TERMINATED', 'RECIPIENT_ACCOUNT_NOT_FOUND', 'SENDER_ACCOUNT_NOT_FOUND', 'CANCELED');

alter type failure_reason owner to postgres;

create type payment_request_status as enum ('PENDING', 'PAID', 'EXPIRED', 'CANCELED');

alter type payment_request_status owner to postgres;

create table accounts
(
    account_number bigint generated always as identity
        constraint pk_accounts
            primary key,
    cpf            varchar(11)
        constraint unique_cpf
            unique,
    cnpj           varchar(14)
        constraint unique_cnpj
            unique,
    name           varchar(255)                                                    not null,
    email          varchar(255)                                                    not null
        constraint unique_email
            unique,
    phone          varchar(11)                                                     not null
        constraint unique_phone
            unique,
    balance        numeric(15, 2)         default 0                                not null
        constraint valid_balance
            check (balance >= (0)::numeric),
    card_number    varchar(16)
        constraint unique_card_number
            unique,
    type           banking.account_type                                            not null,
    status         banking.account_status default 'ACTIVE'::banking.account_status not null,
    created_at     timestamp              default CURRENT_TIMESTAMP                not null,
    frozen_at      timestamp,
    closed_at      timestamp,
    constraint valid_document_type
        check (((type = 'PERSON'::banking.account_type) AND (cpf IS NOT NULL) AND (cnpj IS NULL)) OR
               ((type = 'BUSINESS'::banking.account_type) AND (cnpj IS NOT NULL) AND (cpf IS NULL)) OR ((type = ANY
                                                                                                         (ARRAY ['BANK_REVENUE_ACCOUNT'::banking.account_type, 'EXTERNAL_INVESTMENT_ACCOUNT'::banking.account_type])) AND
                                                                                                        (cpf IS NULL) AND
                                                                                                        (cnpj IS NULL))),
    constraint valid_account_status
        check (((status = 'ACTIVE'::banking.account_status) AND (frozen_at IS NULL) AND (closed_at IS NULL)) OR
               ((status = 'FROZEN'::banking.account_status) AND (frozen_at IS NOT NULL)) OR
               ((status = 'CLOSED'::banking.account_status) AND (closed_at IS NOT NULL)))
);

alter table accounts
    owner to postgres;

create table account_credentials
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

alter table account_credentials
    owner to postgres;

create table transactions
(
    id                bigint generated always as identity
        constraint pk_transactions
            primary key,
    type              banking.transaction_type                                                 not null,
    sender_account    bigint
        constraint fk_sender
            references accounts,
    recipient_account bigint
        constraint fk_recipient
            references accounts,
    pay_request_id    bigint
        constraint unique_payment_request
            unique,
    amount            numeric(15, 2)                                                           not null
        constraint valid_amount
            check (amount > (0)::numeric),
    status            banking.transaction_status default 'PENDING'::banking.transaction_status not null,
    created_at        timestamp                  default CURRENT_TIMESTAMP                     not null,
    completed_at      timestamp,
    payment_method    banking.payment_method,
    card_number       varchar(16),
    constraint validate_transactions
        check (((type = 'DEPOSIT'::banking.transaction_type) AND (sender_account IS NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'WITHDRAW'::banking.transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NULL)) OR
               ((type = 'TRANSFER'::banking.transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL)) OR ((type = 'PAYMENT_REQUEST'::banking.transaction_type) AND
                                                     (status <> 'APPROVED'::banking.transaction_status) AND
                                                     (recipient_account IS NOT NULL)) OR
               ((type = 'PAYMENT_REQUEST'::banking.transaction_type) AND
                (status = 'APPROVED'::banking.transaction_status) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'API_FEE'::banking.transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account = 5000) AND (amount = 0.50)) OR
               ((type = 'OVERNIGHT_PROFIT'::banking.transaction_type) AND (sender_account = 6000) AND
                (recipient_account = 5000)) OR
               ((type = 'OVERNIGHT_INVESTMENT'::banking.transaction_type) AND (sender_account IS NULL) AND
                (recipient_account = 6000)) OR
               ((type = 'INVESTMENT_PROFIT_SIMULATOR'::banking.transaction_type) AND (sender_account = 6000) AND
                (recipient_account = 6000)) OR
               ((type = 'OVERNIGHT_REDEMPTION'::banking.transaction_type) AND (sender_account = 6000) AND
                (recipient_account IS NULL)) OR
               ((type = 'CARD_PAYMENT'::banking.transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL))),
    constraint valid_payment_method
        check (((type = 'DEPOSIT'::banking.transaction_type) AND (payment_method IS NULL)) OR
               ((type = 'WITHDRAW'::banking.transaction_type) AND (payment_method IS NULL)) OR
               ((type = 'TRANSFER'::banking.transaction_type) AND (payment_method IS NULL)) OR
               ((type = 'PAYMENT_REQUEST'::banking.transaction_type) AND (payment_method IS NOT NULL)) OR ((type = ANY
                                                                                                            (ARRAY ['API_FEE'::banking.transaction_type, 'OVERNIGHT_PROFIT'::banking.transaction_type, 'OVERNIGHT_INVESTMENT'::banking.transaction_type, 'REIMBURSEMENT'::banking.transaction_type, 'INVESTMENT_PROFIT_SIMULATOR'::banking.transaction_type, 'OVERNIGHT_REDEMPTION'::banking.transaction_type])) AND
                                                                                                           (payment_method IS NULL)) OR
               ((type = 'CARD_PAYMENT'::banking.transaction_type) AND (payment_method = 'CARD'::banking.payment_method)))
);

alter table transactions
    owner to postgres;

create table audit_logs
(
    log_id             bigint generated always as identity
        constraint pk_log
            primary key,
    transaction_id     bigint
        constraint fk_transaction
            references transactions,
    payment_request_id bigint,
    external_reference uuid,
    sender_account     varchar(255),
    recipient_account  varchar(255),
    amount             numeric(15, 2)                      not null
        constraint valid_amount
            check (amount >= (0)::numeric),
    type               banking.transaction_type            not null,
    result             banking.attempt_result              not null,
    failure_reason     banking.failure_reason,
    date_time          timestamp default CURRENT_TIMESTAMP not null,
    card_number        varchar(16),
    constraint valid_transaction_result
        check (((result = 'SUCCESS'::banking.attempt_result) AND (failure_reason IS NULL)) OR
               ((result = 'FAILED'::banking.attempt_result) AND (failure_reason IS NOT NULL)) OR
               ((type = 'PAYMENT_REQUEST'::banking.transaction_type) AND
                (result = 'PENDING'::banking.attempt_result) AND (failure_reason IS NULL)))
);

alter table audit_logs
    owner to postgres;

create table payment_requests
(
    id                 bigint generated always as identity
        constraint pk_pay_request
            primary key,
    transaction_id     bigint                                                                           not null
        constraint fk_pay_request_transaction
            references transactions,
    sender_account     bigint
        constraint fk_sender
            references accounts,
    recipient_account  bigint                                                                           not null
        constraint fk_recipient
            references accounts,
    external_reference uuid                                                                             not null
        constraint unique_external_reference
            unique,
    payment_method     banking.payment_method                                                           not null,
    payment_code       varchar(255)                                                                     not null
        constraint unique_payment_code
            unique,
    amount             numeric(15, 2)                                                                   not null
        constraint valid_amount
            check (amount > (0)::numeric),
    status             banking.payment_request_status default 'PENDING'::banking.payment_request_status not null,
    created_at         timestamp                      default CURRENT_TIMESTAMP                         not null,
    expires_at         timestamp                      default (CURRENT_TIMESTAMP + '3 days'::interval)  not null,
    completed_at       timestamp
);

alter table payment_requests
    owner to postgres;

alter table transactions
    add constraint fk_pay_request
        foreign key (pay_request_id) references payment_requests;

create table financial_ledger
(
    entry_id          bigint generated always as identity
        constraint pk_financial_ledger
            primary key,
    transaction_id    bigint                              not null
        constraint unique_ledger_transaction
            unique
        constraint fk_ledger_transaction
            references transactions,
    type              banking.transaction_type            not null,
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
        check (((type = 'DEPOSIT'::banking.transaction_type) AND (sender_account IS NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'WITHDRAW'::banking.transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NULL)) OR
               ((type = 'TRANSFER'::banking.transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'PAYMENT_REQUEST'::banking.transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'API_FEE'::banking.transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account = 5000) AND (amount = 0.50)) OR
               ((type = 'OVERNIGHT_PROFIT'::banking.transaction_type) AND (sender_account = 6000) AND
                (recipient_account = 5000)) OR
               ((type = 'OVERNIGHT_INVESTMENT'::banking.transaction_type) AND (sender_account IS NULL) AND
                (recipient_account = 6000)) OR
               ((type = 'REIMBURSEMENT'::banking.transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL)) OR
               ((type = 'OVERNIGHT_REDEMPTION'::banking.transaction_type) AND (sender_account = 6000) AND
                (recipient_account IS NULL)) OR
               ((type = 'CARD_PAYMENT'::banking.transaction_type) AND (sender_account IS NOT NULL) AND
                (recipient_account IS NOT NULL)))
);

alter table financial_ledger
    owner to postgres;

create table bank_treasury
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

alter table bank_treasury
    owner to postgres;

