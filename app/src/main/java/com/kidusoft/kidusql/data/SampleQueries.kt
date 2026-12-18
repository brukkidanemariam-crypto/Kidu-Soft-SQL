package com.kidusoft.kidusql.data

data class SampleQuery(val title: String, val sql: String)

object SampleQueries {
    val all = listOf(
        SampleQuery(
            "Create DB ICT & LECTURE Table",
            """CREATE DATABASE ICT;
USE ICT;
CREATE TABLE LECTURE(
  L_ID INT PRIMARY KEY,
  NAME VARCHAR(12),
  AGE INT,
  SEX CHAR(10),
  SALARY MONEY
);""".trimIndent()
        ),
        SampleQuery(
            "SELECT * FROM LECTURE",
            "SELECT * FROM LECTURE;"
        ),
        SampleQuery(
            "BACKUP & RESTORE ICT",
            """BACKUP DATABASE ICT TO DISK='C:/app/ICT.BACK' WITH DIFFERENTIAL;
RESTORE DATABASE ICT FROM DISK='C:/app/ICT1.BACK' WITH PASSWORD='DIFFERENTIAL';""".trimIndent()
        ),
        SampleQuery(
            "Security: Login, User, Role, Grant",
            """CREATE LOGIN A WITH PASSWORD='123';
CREATE USER A FOR LOGIN A;
CREATE SCHEMA STUDENT AUTHORIZATION A;
CREATE ROLE ABCD;
SP_ADDSRVROLEMEMBER 'bulkadmin','m';
SP_ADDROLEMEMBER 'ABCD','A';
GRANT CREATE TABLE TO A;
GRANT INSERT ON LECTURE TO A WITH GRANT OPTION;
REVOKE SELECT, UPDATE ON LECTURE FROM B;
DENY SELECT, DELETE ON LECTURE TO C;""".trimIndent()
        ),
        SampleQuery(
            "Relationship: Foreign Key Constraint",
            """ALTER TABLE Students
ADD CONSTRAINT FK_Students_Departments
FOREIGN KEY (DeptID) REFERENCES Departments(ID);""".trimIndent()
        )
    )
}
