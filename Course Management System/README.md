# Course Management System (C Implementation)

A C program implementing a course management system similar to Moodle, designed to manage students, exams, and grades with various query operations.

## Project Overview

This system allows users to manage students and exams through command-line queries. It supports two types of exams (Written and Digital), stores student grades, and provides comprehensive validation for all operations.

## Features

### Data Structures

- **Student**: Stores student ID, name, and faculty
- **Exam**: Stores exam ID, type (Written/Digital), and exam info (duration for written, software for digital)
- **ExamGrade**: Links exams to students with grades
- **Enum ExamType**: WRITTEN or DIGITAL
- **Union ExamInfo**: Either duration (int) or software (string)

### Commands Supported

1. **ADD_STUDENT** - Add a new student
2. **ADD_EXAM** - Add a new exam (Written or Digital)
3. **ADD_GRADE** - Add a grade for a student on an exam
4. **UPDATE_EXAM** - Update exam details
5. **UPDATE_GRADE** - Update an existing grade
6. **SEARCH_STUDENT** - Search for a student by ID
7. **SEARCH_GRADE** - Search for a specific grade
8. **DELETE_STUDENT** - Delete a student and all associated grades
9. **LIST_ALL_STUDENTS** - List all students
10. **END** - Terminate the program

### Input Validation

The system validates all inputs according to the following constraints:

**Student ID**: 0 < student_id < 1000  
**Exam ID**: 0 < exam_id < 500  
**Grade**: 0 <= grade <= 100  
**Duration**: 40 <= duration <= 180 (for Written exams)  
**Name**: Length 1-20, only English letters  
**Faculty**: Length 4-30  
**Software**: Length 2-20, only English letters (for Digital exams)

## File Structure

```
.
├── main.c              # Main source code
├── input.txt           # Input queries file
└── output.txt          # Output results file
```

### Input Format

Create an `input.txt` file with one command per line:

```
ADD_STUDENT 101 John Science
ADD_EXAM 201 WRITTEN 120
ADD_GRADE 201 101 85
SEARCH_STUDENT 101
LIST_ALL_STUDENTS
END
```

### Output Format

Results are written to `output.txt` with one response per line:

```
Student: 101 added
Exam: 201 added
Grade 85 added for the student: 101
ID: 101, Name: John, Faculty: Science
ID: 101, Name: John, Faculty: Science
```

## Code Structure

### Data Types

```c
typedef struct {
    int student_id;
    char name[21];
    char faculty[31];
} Student;

typedef enum {
    WRITTEN,
    DIGITAL
} ExamType;

typedef union {
    int duration;
    char software[21];
} ExamInfo;

typedef struct {
    int exam_id;
    ExamType exam_type;
    ExamInfo exam_info;
} Exam;

typedef struct {
    int exam_id;
    int student_id;
    int grade;
} ExamGrade;
```

### Key Functions

- `add_student()`: Validates and adds a new student
- `add_exam()`: Validates and adds a new exam
- `add_grade()`: Links grades to students and exams
- `update_exam()`: Updates existing exam details
- `search_student()`: Searches and displays student info
- `search_grade()`: Searches and displays grade details
- `delete_student()`: Removes student and all associated grades
- `list_all_students()`: Lists all registered students

## Error Handling

The system provides specific error messages for various scenarios:

- Invalid IDs, names, or faculties
- Duplicate entries
- Non-existent records
- Out-of-range values
- Invalid exam types

## Limitations

1. **Fixed Array Sizes**:

   - Maximum 50 students
   - Maximum 50 exams
   - Maximum 100 grades

2. **No Dynamic Memory**: All data structures use static arrays

3. **Case Sensitivity**: Commands and exam types are case-sensitive

4. **No Persistence**: Data exists only during program execution
