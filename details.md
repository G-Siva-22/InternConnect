# Internship Connection with Industry Web Application



### Tech Stack: React + Spring Boot + MySQL



This project is essentially a **job portal focused on internships**, where three types of users interact:



1. **Students**

2. **Industries/Companies**

3. **Admin**



---



# 1. System Architecture



```text

Frontend (React)

       ↓

REST APIs

       ↓

Backend (Spring Boot)

       ↓

MySQL Database

```



### Frontend



* React.js

* React Router

* Axios

* Material UI / Bootstrap



### Backend



* Spring Boot

* Spring Security + JWT Authentication

* Spring Data JPA

* REST APIs



### Database



* MySQL



---



# 2. User Roles



| Role     | Functionalities                                                                   |

| -------- | --------------------------------------------------------------------------------- |

| Student  | Register, Login, Profile, Resume Upload, Search Internships, Apply, Notifications |

| Industry | Register, Post Internships, Review Applications, Schedule Interviews              |

| Admin    | Manage Users, Monitor Activities, Handle Reports                                  |



---



# 3. Major Modules



## Module 1: Authentication



### Student Registration



Fields:



* Name

* Email

* Password

* Phone Number

* College

* Department



### Industry Registration



Fields:



* Company Name

* Email

* Password

* Location

* Website



### Features



* Login

* Logout

* JWT Token Authentication

* Password Encryption (BCrypt)

* Role-Based Access



---



## Module 2: Student Module



### Student Profile



Attributes:



```java

Student

-------

studentId

name

email

phone

college

department

skills

resumeUrl

profilePhoto

```



### Features



#### Create Profile



* Upload resume (PDF)

* Add skills

* Update profile



#### Search Internships



Filter by:



* Location

* Industry Type

* Duration

* Stipend



#### Apply Internship



```text

Student

    ↓

Internship

    ↓

Application Submitted

```



#### Dashboard



Shows:



* Applied internships

* Status



Possible statuses:



* Applied

* Under Review

* Shortlisted

* Rejected

* Selected



---



## Module 3: Industry Module



### Company Profile



```java

Company

-------

companyId

companyName

email

location

website

description

```



### Post Internship



Fields:



```java

Internship

----------

internshipId

title

description

requirements

location

duration

stipend

deadline

companyId

```



### Manage Applications



Industry can:



* View applicants

* Accept applications

* Reject applications

* Shortlist candidates

* Schedule interviews



---



## Module 4: Admin Panel



Admin can:



### User Management



* View all students

* View all companies

* Block users

* Delete users



### Content Monitoring



* Review reports

* Remove inappropriate posts



### Analytics



* Total students

* Total companies

* Total internships

* Applications count



---



## Module 5: Notification System



### Email Notifications



Using:



* Spring Mail Sender



Notifications:



* Application received

* Application shortlisted

* Interview invitation

* Selection/Rejection



### In-App Notifications



```java

Notification

------------

notificationId

userId

message

date

status(read/unread)

```



---



## Module 6: Messaging System



Student ↔ Company communication



Features:



* Send message

* Receive message

* Interview scheduling

* Chat history



---



# 4. Database Design



## Users Table



```sql

users

-----

id

name

email

password

role

created_at

```



---



## Students Table



```sql

students

--------

student_id

user_id

college

department

skills

resume_url

```



---



## Companies Table



```sql

companies

---------

company_id

user_id

company_name

location

website

description

```



---



## Internship Table



```sql

internships

-----------

internship_id

company_id

title

description

requirements

location

duration

stipend

deadline

created_at

```



---



## Applications Table



```sql

applications

------------

application_id

student_id

internship_id

status

applied_date

```



---



## Notifications Table



```sql

notifications

-------------

notification_id

user_id

message

is_read

created_at

```



---



## Messages Table



```sql

messages

--------

message_id

sender_id

receiver_id

content

timestamp

```



---



# 5. Entity Relationship Diagram



```text

User

 |

 |----1 Student

 |

 |----1 Company



Company

   |

   |----< Internship



Student

   |

   |----< Application >---- Internship



User

   |

   |----< Notification



User

   |

   |----< Message

```



---



# 6. REST APIs



## Authentication APIs



| Method | Endpoint                   |

| ------ | -------------------------- |

| POST   | /api/auth/register/student |

| POST   | /api/auth/register/company |

| POST   | /api/auth/login            |



---



## Student APIs



| Method | Endpoint                     |

| ------ | ---------------------------- |

| GET    | /api/student/profile         |

| PUT    | /api/student/profile         |

| POST   | /api/student/upload-resume   |

| GET    | /api/internships             |

| POST   | /api/applications/apply/{id} |

| GET    | /api/student/dashboard       |



---



## Industry APIs



| Method | Endpoint                        |

| ------ | ------------------------------- |

| POST   | /api/company/internship         |

| GET    | /api/company/internships        |

| GET    | /api/company/applications       |

| PUT    | /api/company/application/status |



---



## Admin APIs



| Method | Endpoint             |

| ------ | -------------------- |

| GET    | /api/admin/users     |

| DELETE | /api/admin/user/{id} |

| GET    | /api/admin/reports   |



---



# 7. Frontend Pages (React)



## Common Pages



* Home Page

* Login

* Register

* Forgot Password



---



## Student Pages



* Dashboard

* Profile

* Upload Resume

* Search Internship

* Internship Details

* My Applications

* Notifications

* Chat Page



---



## Industry Pages



* Dashboard

* Company Profile

* Post Internship

* Manage Internships

* Applicants List

* Interview Scheduling

* Notifications

* Chat Page



---



## Admin Pages



* Admin Dashboard

* Manage Students

* Manage Companies

* Reports

* Analytics



---



# 8. Security Features



### Spring Security + JWT



Authentication Flow:



```text

User Login

      ↓

JWT Token Generated

      ↓

Token Sent to React

      ↓

Stored in Local Storage

      ↓

Every API Request Uses Token

```



### Additional Security



* BCrypt password encryption

* Role-based authorization

* Input validation

* SQL Injection prevention (JPA)

* CORS configuration

* Exception handling



---



