BEGIN TRANSACTION;

DROP TABLE IF EXISTS transfer;
DROP SEQUENCE IF EXISTS seq_transfer_id;

DROP TABLE IF EXISTS account;
DROP SEQUENCE IF EXISTS seq_account_id;

DROP TABLE IF EXISTS tebucks_user;
DROP SEQUENCE IF EXISTS seq_user_id;


CREATE SEQUENCE seq_user_id
  INCREMENT BY 1
  START WITH 1001
  NO MAXVALUE;

CREATE TABLE tebucks_user (
	user_id int NOT NULL DEFAULT nextval('seq_user_id'),
	username varchar(50) UNIQUE NOT NULL,
	password_hash varchar(200) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    email VARCHAR(50),
	role varchar(20),
	CONSTRAINT PK_tebucks_user PRIMARY KEY (user_id),
	CONSTRAINT UQ_username UNIQUE (username)
);

CREATE SEQUENCE seq_account_id
  INCREMENT BY 1
  START WITH 1001
  NO MAXVALUE;
  
CREATE TABLE account (
	account_id int NOT NULL DEFAULT nextval('seq_account_id'),
	user_id int NOT NULL,
	balance decimal NOT NULL DEFAULT 1000.0,
	CONSTRAINT PK_account PRIMARY KEY (account_id),
	CONSTRAINT FK_tebucks_user FOREIGN KEY (user_id)
	REFERENCES tebucks_user(user_id)
);

CREATE SEQUENCE seq_transfer_id
  INCREMENT BY 1
  START WITH 1001
  NO MAXVALUE;
  
CREATE TABLE transfer (
	transfer_id int NOT NULL DEFAULT nextval('seq_transfer_id'),
	sender_id int NOT NULL,
	receiver_id int NOT NULL,
	amount decimal NOT NULL,
	transfer_type VARCHAR(50) NOT NULL,
	transfer_status VARCHAR(50) NOT NULL,
	CONSTRAINT PK_transfer PRIMARY KEY (transfer_id),
	CONSTRAINT FK_sender FOREIGN KEY (sender_id) 
		REFERENCES tebucks_user(user_id),
	CONSTRAINT FK_receiver FOREIGN KEY (receiver_id) 
		REFERENCES tebucks_user(user_id)
);


COMMIT;
