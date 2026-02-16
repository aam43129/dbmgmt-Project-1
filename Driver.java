/**
 * Copyright (c) 2025 Sami Menik, PhD. All rights reserved.
 * 
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 * This software is provided "as is," without warranty of any kind.
 */
package uga.csx370.mydbimpl;

import java.util.List;

import uga.csx370.mydb.Relation;
import uga.csx370.mydb.RelationBuilder;
import uga.csx370.mydb.Type;

// things to import
import uga.csx370.mydb.*;
import uga.csx370.mydbimpl.*;

public class Driver {
    
    public static void main(String[] args) {
        // Following is an example of how to use the relation class.
        // This creates a table with three columns with below mentioned
        // column names and data types.
        // After creating the table, data is loaded from a CSV file.
        // Path should be replaced with a correct file path for a compatible
        // CSV file.
        /*Relation rel1 = new RelationBuilder()
                .attributeNames(List.of("Col01_Name", "Col02_Name", "Col03_Name"))
                .attributeTypes(List.of(Type.INTEGER, Type.STRING, Type.DOUBLE))
                .build();
        rel1.loadData("/path/to/exported/csv_file");
        rel1.print();*/

        // my version for activity 2
        /*System.out.println("aam43129");
        Relation myRelation1 = new RelationBuilder()
                .attributeNames(List.of("ID", "name", "dept_name", "salary"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        myRelation1.loadData("/Users/aasthamishra/UGA/CSCI4370/activity2file/instructor_export.csv");
        myRelation1.print();
        System.out.println("aam43129");
        Relation myRelation2 = new RelationBuilder()
                .attributeNames(List.of("dept_name", "building", "budget"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        myRelation2.loadData("/Users/aasthamishra/UGA/CSCI4370/activity2file/mysql-files/department_export.csv");
        myRelation2.print();
        System.out.println("aam43129");*/

        //query to test my section
        // table 1 (department)
        /*Relation table1 = new RelationBuilder()
                .attributeNames(List.of("dept_name", "building", "budget"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        table1.loadData("/Users/aasthamishra/UGA/CSCI4370/activity2file/mysql-files/department_export.csv");
        //table1.print();
        // table 2 (classroom)
        Relation table2 = new RelationBuilder()
                .attributeNames(List.of("building", "room_number", "capacity"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        table2.loadData("/Users/aasthamishra/UGA/CSCI4370/activity2file/mysql-files/classroom_export.csv");
        //table2.print();
        // test
        RA raTester = new RAImpl();
        Relation unionTestResults = raTester.union(table1, table2);
        System.out.println("union test results");
        unionTestResults.print();
        Relation intersectTestResults = raTester.intersect(table1, table2);
        System.out.println("intersect test results");
        intersectTestResults.print();*/

        /*//my query
        //tables: instructor, advisor, student
        Relation studentTable = new RelationBuilder()
                .attributeNames(List.of("studentID", "studentName", "studentDept", "totalCredits"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        studentTable.loadData("/Users/aasthamishra/UGA/CSCI4370/activity2file/mysql-files/student_export.csv");
        Relation instructorTable = new RelationBuilder()
                .attributeNames(List.of("instructorID", "advisorName", "instructorDept", "Salary"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        instructorTable.loadData("/Users/aasthamishra/UGA/CSCI4370/activity2file/mysql-files/instructor_export.csv");
        Relation advisorTable = new RelationBuilder()
                .attributeNames(List.of("studentID", "instructorID"))
                .attributeTypes(List.of(Type.STRING, Type.STRING))
                .build();
        advisorTable.loadData("/Users/aasthamishra/UGA/CSCI4370/activity2file/mysql-files/advisor_export.csv");

        // SQL query in english
        System.out.println("Upper Classmen Computer Science Students (higher than 60 credits) and their advisors who are highly-paid (make more than $100000)");

        RA raQuery = new RAImpl();
        Predicate upperclassmenStudents = row -> {
            int deptIndex = studentTable.getAttrIndex("studentDept");
            int creditsIndex = studentTable.getAttrIndex("totalCredits");
            return row.get(deptIndex).getAsString().equals("Comp. Sci.") && row.get(creditsIndex).getAsDouble() > 60;
        }; //upperclassmen predicate
        Predicate advisorsWHighSalary = row -> {
             int salary = instructorTable.getAttrIndex("Salary");
             return row.get(salary).getAsDouble() > 100000;
        }; //advisors with high salary predicate

        // statements using the different methods:
        //select those who are considered upper classmen from the students
        Relation upperclassmen = raQuery.select(studentTable, upperclassmenStudents);
        //select people with high salaries from the list of instructors
        Relation highPaidInstructors = raQuery.select(instructorTable, advisorsWHighSalary);
        //join the students to the advisors
        Relation studentsJoinAdvisor = raQuery.join(upperclassmen, advisorTable);
        //join the students and advisors to the instructors
        Relation saJoinInstructor = raQuery.join(studentsJoinAdvisor, highPaidInstructors);
        //create the final table
        Relation results = raQuery.project(saJoinInstructor, List.of("studentName", "totalCredits", "advisorName", "Salary"));
        results.print();*/


























        /*//Melayah's Query

        RA ra = new RAImpl();

        Relation takes = new RelationBuilder()
                .attributeNames(List.of("ID", "course_id", "sec_id", "semester", "year", "grade"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.STRING, Type.INTEGER, Type.STRING))
                .build();
        takes.loadData("/Users/aasthamishra/UGA/CSCI4370/activity2file/mysql-files/takes_export.csv");

        Relation course = new RelationBuilder()
                .attributeNames(List.of("course_id", "title", "dept_name", "credits"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        course.loadData("/Users/aasthamishra/UGA/CSCI4370/activity2file/mysql-files/course_export.csv");

        Relation student = new RelationBuilder()
                .attributeNames(List.of("ID", "name", "dept_name", "tot_cred"))
                .attributeTypes(List.of(Type.STRING, Type.STRING, Type.STRING, Type.DOUBLE))
                .build();
        student.loadData("/Users/aasthamishra/UGA/CSCI4370/activity2file/mysql-files/student_export.csv");

        // takes course on course_id, then student on ID
        Relation joined = ra.join(ra.join(takes, course), student);

        int gradeIdx = joined.getAttrIndex("grade");
        int deptIdx= joined.getAttrIndex("dept_name"); // might be merged; should still represent course.dept_name after first join

        Relation selected = ra.select(joined, row ->
                row.get(gradeIdx).getAsString().equals("C-") &&
                row.get(deptIdx).getAsString().equals("Comp. Sci.")
        );

        Relation result = ra.project(selected,
                List.of("ID", "name", "dept_name", "course_id", "title", "semester", "year", "grade")
        );

        System.out.println("Query: List of classes that Computer Science Students have failed (received a C-).");
        result.print(); */
    }
}
