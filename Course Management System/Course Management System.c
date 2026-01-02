#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#define buf_for_name 20 // max 20 + overflow flag
#define buf_for_fac 30  // max 30 + overflow flag
#define buf_for_sw 20   // max 20 + overflow flag

// Struct for Student
typedef struct
{
    int student_id;            // Unique ID of the student
    char name[buf_for_name];   // Student's name
    char faculty[buf_for_fac]; // Student's faculty
} Student;

// Struct for ExamGrade
typedef struct
{
    int exam_id;    // Unique ID of the exam
    int student_id; // Unique ID of the student
    int grade;      // Student's grade in the exam
} ExamGrade;

// Enumeration for ExamType
typedef enum
{
    WRITTEN,
    DIGITAL
} ExamType;

// Union for ExamInfo
typedef union
{
    int duration;              // Duration of the written exam (in minutes)
    char software[buf_for_sw]; // Software required for the digital exam
} ExamInfo;

// Struct for Exam
typedef struct
{
    int exam_id;        // Unique ID of the exam
    ExamType exam_type; // Type of the exam (Written or Digital)
    ExamInfo exam_info; // Additional information about the exam
} Exam;

// Global arrays
Student students[50];
Exam exams[50];
ExamGrade grades[100];
int student_count = 0; // size of table STUDENT
int exam_count = 0;    // size of table EXAM
int grade_count = 0;   // size of table Grade

// Function Prototypes
void add_student(int student_id, const char *name, const char *faculty, FILE *output);
void add_exam(int exam_id, ExamType exam_type, ExamInfo exam_info, FILE *output);
void add_grade(int exam_id, int student_id, int grade, FILE *output);
void update_exam(int exam_id, ExamType new_exam_type, ExamInfo new_exam_info, FILE *output);
void update_grade(int exam_id, int student_id, int new_grade, FILE *output);
void search_student(int student_id, FILE *output);
void search_grade(int exam_id, int student_id, FILE *output);
void delete_student(int student_id, FILE *output);
void list_all_students(FILE *output);

int main()
{
    FILE *input_file = fopen("input.txt", "r");
    FILE *output_file = fopen("output.txt", "w");
    char command[100];

    while (fgets(command, sizeof(command), input_file)) // Read next line of data
    {
        char op[50];
        sscanf(command, "%s", op); // Read command
        //---------------------------------
        if (strcmp(op, "ADD_STUDENT") == 0)
        {
            int student_id;
            char name[buf_for_name + 1], faculty[buf_for_fac + 1];
            sscanf(command, "%*s %d %21s %31s", &student_id, name, faculty); // get parameters
            add_student(student_id, name, faculty, output_file);
        }
        //---------------------------------
        else if (strcmp(op, "ADD_EXAM") == 0)
        {
            int exam_id, duration;
            char exam_id_len[10];
            char software[buf_for_sw];
            char type[10];
            ExamInfo exam_info;
            sscanf(command, "%*s %d", &exam_id);             // get int parameters
            sscanf(command, "%*s %s %s", exam_id_len, type); // get string parameters
            if (strcmp(type, "WRITTEN") == 0)
            {
                sscanf(command + strlen(op) + strlen(exam_id_len) + strlen(type) + 3, "%d", &duration);
                exam_info.duration = duration;
                add_exam(exam_id, WRITTEN, exam_info, output_file);
            }
            else if (strcmp(type, "DIGITAL") == 0)
            {
                sscanf(command + strlen(op) + strlen(exam_id_len) + strlen(type) + 3, "%21s", software);
                strcpy(exam_info.software, software);
                add_exam(exam_id, DIGITAL, exam_info, output_file);
            }
            else
            {
                fprintf(output_file, "Invalid exam type\n");
            }
        }
        //---------------------------------
        else if (strcmp(op, "ADD_GRADE") == 0)
        {
            int exam_id, student_id, grade;
            sscanf(command, "%*s %d %d %d", &exam_id, &student_id, &grade); // get parameters
            add_grade(exam_id, student_id, grade, output_file);
        }
        //---------------------------------
        else if (strcmp(op, "UPDATE_EXAM") == 0)
        {
            int exam_id, duration;
            char exam_id_len[10];
            char software[buf_for_sw];
            char type[10];
            ExamInfo exam_info;
            sscanf(command, "%*s %d", &exam_id);             // get int parameters
            sscanf(command, "%*s %s %s", exam_id_len, type); // get string parameters
            if (strcmp(type, "WRITTEN") == 0)
            {
                sscanf(command + strlen(op) + strlen(exam_id_len) + strlen(type) + 3, "%d", &duration);
                exam_info.duration = duration;
                update_exam(exam_id, WRITTEN, exam_info, output_file);
            }
            else if (strcmp(type, "DIGITAL") == 0)
            {
                sscanf(command + strlen(op) + strlen(exam_id_len) + strlen(type) + 3, "%30s", software);
                strcpy(exam_info.software, software);
                update_exam(exam_id, DIGITAL, exam_info, output_file);
            }
            else
            {
                fprintf(output_file, "Invalid exam type\n");
            }
        }
        //---------------------------------
        else if (strcmp(op, "UPDATE_GRADE") == 0)
        {
            int exam_id, student_id, new_grade;
            sscanf(command, "%*s %d %d %d", &exam_id, &student_id, &new_grade); // get parameters
            update_grade(exam_id, student_id, new_grade, output_file);
        }
        //---------------------------------
        else if (strcmp(op, "SEARCH_STUDENT") == 0)
        {
            int student_id;
            sscanf(command, "%*s %d", &student_id); // get parameters
            search_student(student_id, output_file);
        }
        //---------------------------------
        else if (strcmp(op, "SEARCH_GRADE") == 0)
        {
            int exam_id, student_id;
            sscanf(command, "%*s %d %d", &exam_id, &student_id); // get parameters
            search_grade(exam_id, student_id, output_file);
        }
        //---------------------------------
        else if (strcmp(op, "DELETE_STUDENT") == 0)
        {
            int student_id;
            sscanf(command, "%*s %d", &student_id); // get parameters
            delete_student(student_id, output_file);
            //---------------------------------
        }
        else if (strcmp(op, "LIST_ALL_STUDENTS") == 0)
        {
            list_all_students(output_file);
        }
        //---------------------------------
        else if (strcmp(op, "END") == 0)
        {
            break;
        }
    }

    fclose(input_file);
    fclose(output_file);
    return 0;
}

// ---------------------- The block of Functions ----------------------------
void add_student(int student_id, const char *name, const char *faculty, FILE *output)
{
    // Checking existing data.................
    for (int i = 0; i < student_count; i++)
    {
        if (students[i].student_id == student_id)
        {
            fprintf(output, "Student: %d already exists\n", student_id);
            students[student_count].student_id = student_id;
            strcpy(students[student_count].name, name);
            strcpy(students[student_count].faculty, faculty);
            return;
        }
    }
    // Checking id...........................
    if (student_id <= 0 || student_id > 1000)
    {
        fprintf(output, "Invalid student id\n");
        return;
    }
    // Checking name.........................
    if (strlen(name) <= 1 || strlen(name) > 20 || strspn(name, "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ") != strlen(name))
    {
        fprintf(output, "Invalid name\n");
        return;
    }
    // Checking faculty......................
    int q = strlen(faculty);
    if (strlen(faculty) <= 4 || strlen(faculty) > 30)
    {
        fprintf(output, "Invalid faculty\n");
        return;
    }
    // Add student............................
    students[student_count].student_id = student_id;
    strcpy(students[student_count].name, name);
    strcpy(students[student_count].faculty, faculty);
    student_count++;
    fprintf(output, "Student: %d added\n", student_id);
}
//-----------------------------------------------------------------------------
void add_exam(int exam_id, ExamType exam_type, ExamInfo exam_info, FILE *output)
{
    // Checking existing data..............
    for (int i = 0; i < exam_count; i++)
    {
        if (exams[i].exam_id == exam_id)
        {
            fprintf(output, "Exam: %d already exists\n", exam_id);
            exams[exam_count].exam_id = exam_id;
            exams[exam_count].exam_type = exam_type;
            exams[exam_count].exam_info = exam_info;
            return;
        }
    }
    // Checking exid.....................
    if (exam_id <= 0 || exam_id >= 500)
    {
        fprintf(output, "Invalid exam id\n");
        return;
    }
    // Checking type......................
    if (exam_type == WRITTEN)
    {
        // Checking duration..............
        if (exam_info.duration < 40 || exam_info.duration > 180)
        {
            fprintf(output, "Invalid duration\n");
            return;
        }
    }
    else if (exam_type == DIGITAL)
    // Checking software.................
    {
        if (strspn(exam_info.software, "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ") != strlen(exam_info.software))
        {
            fprintf(output, "Invalid software\n");
            return;
        }
    }
    else
    {
        // Checking type...................
        fprintf(output, "Invalid exam type\n");
        return;
    }
    // Add exam............................
    exams[exam_count].exam_id = exam_id;
    exams[exam_count].exam_type = exam_type;
    exams[exam_count].exam_info = exam_info;
    exam_count++;
    fprintf(output, "Exam: %d added\n", exam_id);
}
//---------------------------------------------------------------------------
void add_grade(int exam_id, int student_id, int grade, FILE *output)
{
    // Search exam data.......................
    int exam_found = 0, student_found = 0;

    for (int i = 0; i < exam_count; i++)
    {
        if (exams[i].exam_id == exam_id)
        {
            exam_found = 1;
            break;
        }
    }
    // Checking exam id......................
    if (exam_id <= 0 || exam_id > 500)
    {
        fprintf(output, "Invalid exam id\n");
        return;
    }
    // Checking exam data....................
    if (!exam_found)
    {
        fprintf(output, "Exam not found\n");
        return;
    }
    // Search student data...................
    for (int i = 0; i < student_count; i++)
    {
        if (students[i].student_id == student_id)
        {
            student_found = 1;
            break;
        }
    }
    // Checking student id...................
    if (student_id <= 0 || student_id > 1000)
    {
        fprintf(output, "Invalid student id\n");
        return;
    }
    // Checking student data.................
    if (!student_found)
    {
        fprintf(output, "Student not found\n");
        return;
    }
    // Checking grade........................
    if (grade < 0 || grade > 100)
    {
        fprintf(output, "Invalid grade\n");
        return;
    }
    // Add grade............................
    grades[grade_count].exam_id = exam_id;
    grades[grade_count].student_id = student_id;
    grades[grade_count].grade = grade;
    grade_count++;
    fprintf(output, "Grade %d added for the student: %d\n", grade, student_id);
}
//-----------------------------------------------------------------------------
void update_exam(int exam_id, ExamType new_exam_type, ExamInfo new_exam_info, FILE *output)
{
    // Search exam...............................
    for (int i = 0; i < exam_count; i++)
    {
        if (exams[i].exam_id == exam_id)
        {
            // Checking type......................
            if (new_exam_type == WRITTEN)
            {
                // Checking duration..............
                if (new_exam_info.duration < 40 || new_exam_info.duration > 180)
                {
                    fprintf(output, "Invalid duration\n");
                    return;
                }
            }
            else if (new_exam_type == DIGITAL)
            // Checking software.................
            {
                if (strspn(new_exam_info.software, "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ") != strlen(new_exam_info.software))
                {
                    fprintf(output, "Invalid software\n");
                    return;
                }
            }
            else
            {
                fprintf(output, "Invalid exam type\n");
                return;
            }
            // Update exam.......................
            exams[i].exam_type = new_exam_type;
            exams[i].exam_info = new_exam_info;
            fprintf(output, "Exam: %d updated\n", exam_id);
            return;
        }
    }
}
//-----------------------------------------------------------------------------
void update_grade(int exam_id, int student_id, int new_grade, FILE *output)
{
    // Search grade...........................
    for (int i = 0; i < grade_count; i++)
    {
        if (grades[i].exam_id == exam_id && grades[i].student_id == student_id)
        {
            // Check grade.....................
            if (new_grade < 0 || new_grade > 100)
            {
                fprintf(output, "Invalid grade\n");
                return;
            }
            else
            {
                // Update grade...............
                grades[i].grade = new_grade;
                fprintf(output, "Grade %d updated for the student: %d\n", new_grade, student_id);
                return;
            }
        }
    }
}
//-----------------------------------------------------------------------------
void search_student(int student_id, FILE *output)
{
    // Search student........................
    for (int i = 0; i < student_count; i++)
    {
        if (students[i].student_id == student_id)
        {
            fprintf(output, "ID: %d, Name: %s, Faculty: %s\n", student_id, students[i].name, students[i].faculty);
            return;
        }
    }
    // Checking id...........................
    if (student_id <= 0 || student_id > 1000)
    {
        fprintf(output, "Invalid student id\n");
        return;
    }
    fprintf(output, "Student not found\n");
}
//-----------------------------------------------------------------------------
void search_grade(int exam_id, int student_id, FILE *output)
{
    int st_found = 0;
    // Search grade.....................................
    for (int i = 0; i < grade_count; i++)
    {
        if (grades[i].student_id == student_id)
        {
            st_found = 1;
            if (grades[i].exam_id == exam_id)
            {
                // search data in table Students........
                char n[buf_for_name];
                for (int q = 0; q < student_count; q++)
                {
                    if (students[q].student_id == student_id)
                    {
                        strcpy(n, students[q].name);
                        break;
                    }
                }
                // Search data in table Exam............
                int d;
                char s[buf_for_sw];
                for (int w = 0; w < exam_count; w++)
                {
                    if (exams[w].exam_id == exam_id)
                    {
                        if (exams[w].exam_type == WRITTEN)
                        {
                            fprintf(output, "Exam: %d, Student: %d, Name: %s, Grade: %d, Type: WRITTEN, Info: %d\n", exam_id, student_id, n, grades[i].grade, exams[w].exam_info.duration);
                        }
                        else
                        {
                            fprintf(output, "Exam: %d, Student: %d, Name: %s, Grade: %d, Type: DIGITAL, Info: %s\n", exam_id, student_id, n, grades[i].grade, exams[w].exam_info.software);
                        }
                        break;
                    }
                }
                return;
            }
        }
    }
    // Checking student id...........................
    if (student_id <= 0 || student_id > 1000)
    {
        fprintf(output, "Invalid student id\n");
        return;
    }
    // Checking exam id...........................
    if (exam_id <= 0 || exam_id > 500)
    {
        fprintf(output, "Invalid exam id\n");
        return;
    }
    if (!st_found)
    {
        fprintf(output, "Student not found\n");
    }
    else
    {
        fprintf(output, "Exam not found\n");
    }
}
//-----------------------------------------------------------------------------
void delete_student(int student_id, FILE *output)
{
    // Search student .....................................
    for (int i = 0; i < student_count; i++)
    {
        if (students[i].student_id == student_id)
        {
            // Shift data in table Students................
            for (int j = i; j < student_count - 1; j++)
            {
                students[j] = students[j + 1];
            }
            student_count--;
            fprintf(output, "Student: %d deleted\n", student_id);
            // Search student`s grades....................
            for (int e = 0; e < grade_count + 1; e++)
            {
                if (grades[e].student_id == student_id)
                {
                    // Shift data in table Grades.........
                    for (int k = e; k < grade_count - 1; k++)
                    {
                        grades[k] = grades[k + 1];
                    }
                    grade_count--;
                }
            }
            return;
        }
    }
    // Checking id...........................
    if (student_id <= 0 || student_id > 1000)
    {
        fprintf(output, "Invalid student id\n");
        return;
    }
    else
    {
        fprintf(output, "Student not found\n");
    }
}
//-----------------------------------------------------------------------------
void list_all_students(FILE *output)
{
    for (int i = 0; i < student_count; i++)
    {
        fprintf(output, "ID: %d, Name: %s, Faculty: %s\n", students[i].student_id, students[i].name, students[i].faculty);
    }
}