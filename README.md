## StreamFlix

When StreamFlix starts with a fresh **MySQL** database, it runs setup scripts that add sample data. One script adds **The Clockwork Garden** as a film and links it to a minimum age of **9**. MySQL stores the film and the age rating in separate tables. A saved query called a **view** matches them and gives the application one result with the title, type, and minimum age.

When you open the page, **React** asks for the catalogue. **Nginx** forwards that request to **Spring Boot**. Spring Boot uses **JDBC** to run the MySQL query and gets back the film’s name, its type (`FILM`), and its minimum age (`9`). Spring Boot sends those values back to React as **JSON**, a format the browser can read.

React puts the three values into a line on the page. It adds `age` before the number and `+` after it, so `9` becomes `age 9+`. The result is **The Clockwork Garden (FILM, age 9+)**.
