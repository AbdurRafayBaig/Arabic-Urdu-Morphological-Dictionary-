**Arabic–Urdu Morphological Dictionary
Overview**

Arabic–Urdu Morphological Dictionary is a Java-based desktop application that provides an advanced dictionary system for Arabic language with Urdu meanings. It supports morphological analysis, <br>
including:  <br>

Root-based search <br>
Lemma-based search  <br>
Pattern / regex search <br>
Reverse search by meaning <br>
Word segmentation <br>
Root extraction <br>
Lemmatization <br>

The system uses a MySQL database and provides a Swing-based GUI for easy interaction. <br>

**✨ Features  <br>
📚 Word Management**  <br>
Add, update, delete words  <br>

**Store:**  <br>

Arabic form  <br>
Base form (lemma) <br>
Urdu meaning <br>
Part of speech <br>
Root letters <br>

**🌱 Root Management**  <br>

Add, update, delete roots  <br>
 
**Browse words by root** <br>

🧩 Morphological Analysis (Using AlKhalil Analyzer)  <br>
Root extraction  <br>
Lemmatization  <br>
Word segmentation (prefix, stem, suffix)  <br>

**🔍 Advanced Search**  <br>

 Exact search  <br>
 Substring search  <br>
 Regex (pattern) search  <br>
 Reverse search (by Urdu meaning)  <br>
 Browse by root  <br>
 Browse by lemma  <br>
 Browse by pattern  <br>

**🗃️ Database**  <br>

MySQL backend  <br>
Fully relational  <br>
Uses foreign keys and constraints  <br>
Auto-increment IDs  <br>

**🖥️ User Interface**  <br>

Java Swing GUI  <br>

**Multiple screens:**  <br>

Main menu  <br>
Word management  <br>
Root management  <br>
Search screens  <br>
Morphology tools  <br>

**🏗️ Project Architecture**  <br>

com.dictionary  <br>
 ├── business        → Business Logic (BO)  <br>
 ├── dataaccess      → DAO & Database Access  <br>
 ├── dto             → Data Transfer Objects  <br>
 ├── presentation    → Swing GUI  <br>
 └── test            → Test / Bootstrap  <br>


**Architecture pattern used:**  <br>

✅ Layered Architecture (UI → Business → DAO → Database)  <br>

**🛠️ Technologies Used**  <br>

Java (JDK 8+)  <br>
Swing (GUI)  <br>
MySQL  <br>
JDBC  <br>
AlKhalil2 Arabic Morphological Analyzer  <br>
Eclipse IDE  <br>
