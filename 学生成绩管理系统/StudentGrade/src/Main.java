import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Main {
    static int getDisplayWidth(String str){
        int w;
        double width = 0;
        for (char c : str.toCharArray()) width += (c >= '\u4e00' && c <= '\u9fa5') || (c >= '\uff00' && c <= '\uffef') ? 1.67 : 1;
        w = (int) Math.round(width);
        return w;
    }

    public static void main(String[] args) {
        int systemVersion = 1;
        String systemName = "学生成绩管理系统";
        boolean isRunning = true;

        System.out.println("=== " + systemName + " v" + systemVersion + " ===");

        StudentService studentService = new StudentServiceImpl();

        while (isRunning) {
            System.out.println("\n请选择操作：\n1. 添加学生\n2. 查询所有学生\n3. 根据学号查询学生\n4. 修改学生信息\n5. 删除学生\n6. 计算平均分\n7. 退出系统");

            try {
                Scanner scanner = new Scanner(System.in);
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        System.out.print("请输入学号：");
                        int id = Integer.parseInt(scanner.nextLine());
                        System.out.print("请输入姓名：");
                        String name = scanner.nextLine();
                        System.out.print("请输入年龄：");
                        int age = scanner.nextInt();
                        System.out.print("请输入成绩：");
                        double score = scanner.nextDouble();

                        studentService.addStudent(new Student(id, name, age, score));
                        System.out.println("学生添加成功！");
                        break;

                    case 2:
                        System.out.println("所有学生信息：");
                        List<Student> students = studentService.getAllStudents();
                        if (students.isEmpty()) System.out.println("暂无学生数据");
                        else {
                            System.out.printf("%-14s %-17s %-6s %-9s\n", "学号", "姓名", "年龄", "分数");
                            System.out.println("-----------------------------------------------------");
                            for (Student s : students) {
                                System.out.printf(String.format("%-16s", s.getId()));
                                String space = " ".repeat(20 - getDisplayWidth(s.getName()));
                                System.out.print(String.format(s.getName()) + space);
                                System.out.printf(String.format("%-7s %-9.1f\n", s.getAge(), s.getScore()));
                            }
                        }
                        break;

                    case 3:
                        System.out.print("请输入要查询的学号：");
                        int searchId = Integer.parseInt(scanner.nextLine());
                        Student foundStudent = studentService.getStudentById(searchId);
                        System.out.println("查询结果：" + foundStudent);
                        break;

                    case 4:
                        System.out.print("请输入要修改的学生学号：");
                        int updateId = Integer.parseInt(scanner.nextLine());
                        Student studentToUpdate = studentService.getStudentById(updateId);
                        System.out.println("当前学生信息：" + studentToUpdate);

                        System.out.print("请输入新学号（直接回车保留原学号）：");
                        String idInput = scanner.nextLine();
                        int newId;
                        if (idInput.isBlank()) newId = studentToUpdate.getId();
                        else newId = Integer.parseInt(idInput);

                        System.out.print("请输入新姓名（直接回车保留原姓名）：");
                        String newName = scanner.nextLine();
                        if (newName.isBlank()) newName = studentToUpdate.getName();

                        System.out.print("请输入新年龄（直接回车保留原年龄）：");
                        String ageInput = scanner.nextLine();
                        int newAge;
                        if (ageInput.isBlank()) newAge = studentToUpdate.getAge();
                        else newAge = Integer.parseInt(ageInput);

                        System.out.print("请输入新成绩（直接回车保留原成绩）：");
                        String scoreInput = scanner.nextLine();
                        double newScore;
                        if (scoreInput.isBlank()) newScore = studentToUpdate.getScore();
                        else newScore = Double.parseDouble(scoreInput);

                        studentService.updateStudent(updateId, newId, newName, newAge, newScore);
                        System.out.println("学生信息修改成功！");
                        break;

                    case 5:
                        System.out.print("请输入要删除的学生学号：");
                        int deleteId = Integer.parseInt(scanner.nextLine());
                        studentService.deleteStudent(deleteId);
                        System.out.println("学生删除成功！");
                        break;

                    case 6:
                        double average = studentService.calculateAverageScore();
                        System.out.printf("所有学生的平均成绩：%.2f\n", average);
                        break;

                    case 7:
                        isRunning = false;
                        System.out.println("系统退出中...");
                        scanner.close();
                        break;

                    default:
                        System.out.println("无效选项，请输入1-7之间的数字！");
                }
            } catch (StudentNotFoundException e) { System.out.println("错误：" + e.getMessage()); }
            catch (InvalidStudentException e) { System.out.println("输入错误：" + e.getMessage()); }
            catch (NumberFormatException e){ System.out.println("输入格式错误，请输入正确的数字！"); }
            catch (Exception e) { System.out.println("系统错误：" + e.getMessage()); }
        }
    }
}

class Student {
    private int id;
    private String name;
    private int age;
    private double score;

    public Student(int id, String name, int age, double score) throws InvalidStudentException {
        validateId(id);
        validateName(name);
        validateAge(age);
        validateScore(score);

        this.id = id;
        this.name = name;
        this.age = age;
        this.score = score;
    }

    // 数据校验方法
    private void validateId(int id) throws InvalidStudentException { if (id <= 0) throw new InvalidStudentException("学号不能为空且必须大于 0"); }
    private void validateName(String name) throws InvalidStudentException { if (name == null || name.isBlank()) throw new InvalidStudentException("姓名不能为空"); }
    private void validateAge(int age) throws InvalidStudentException { if (age < 17 || age > 35) throw new InvalidStudentException("年龄必须在17-35之间"); }
    private void validateScore(double score) throws InvalidStudentException { if (score < 0 || score > 100) throw new InvalidStudentException("成绩必须在0-100之间"); }

    // Getter方法
    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public double getScore() { return score; }

    // Setter方法（带数据校验）
    public void setId(int id) throws InvalidStudentException {
        validateId(id);
        this.id = id;
    }

    public void setName(String name) throws InvalidStudentException {
        validateName(name);
        this.name = name;
    }
    public void setAge(int age) throws InvalidStudentException {
        validateAge(age);
        this.age = age;
    }
    public void setScore(double score) throws InvalidStudentException {
        validateScore(score);
        this.score = score;
    }

    @Override
    public String toString() { return "Student{" + "学号='" + id + '\'' + ", 姓名='" + name + '\'' + ", 年龄=" + age + ", 成绩=" + score + '}'; }
}

interface StudentService {
    void addStudent(Student student) throws InvalidStudentException;
    List<Student> getAllStudents();
    Student getStudentById(int id) throws StudentNotFoundException;
    void updateStudent(int originalId, int newId, String newName, int newAge, double newScore)
            throws StudentNotFoundException, InvalidStudentException;
    void deleteStudent(int id) throws StudentNotFoundException;
    double calculateAverageScore();
}

class StudentServiceImpl implements StudentService {
    private final List<Student> studentList = new ArrayList<>();

    @Override
    public void addStudent(Student student) throws InvalidStudentException {
        for (Student s : studentList) {
            if (s.getId() == student.getId()) { throw new InvalidStudentException("学号 " + student.getId() + " 已被占用，请使用其他学号"); }
            if (s.getName().equals(student.getName())) { throw new InvalidStudentException("姓名 " + student.getName() + " 已被占用，请使用其他姓名"); }
        }
        studentList.add(student);
    }

    @Override
    public List<Student> getAllStudents() {
        List<Student> sortedList = new ArrayList<>(studentList);
        Collections.sort(sortedList, Comparator.comparing(Student::getId));
        return sortedList;
    }

    @Override
    public Student getStudentById(int id) throws StudentNotFoundException {
        for (Student student : studentList) if (student.getId() == id) return student;
        throw new StudentNotFoundException("学号为" + id + "的学生不存在");
    }

    @Override
    public void updateStudent(int originalId, int newId, String newName, int newAge, double newScore)
            throws StudentNotFoundException, InvalidStudentException {
        Student student = getStudentById(originalId);

        if (newId != student.getId()) {
            for (Student s : studentList) { if (s.getId() == newId) throw new InvalidStudentException("学号 " + newId + " 已被占用，请使用其他学号"); }
            student.setId(newId);
        }

        if (!newName.equals(student.getName())) {
            for (Student s : studentList) { if (s.getName().equals(newName)) throw new InvalidStudentException("姓名 " + newName + " 已被占用，请使用其他姓名"); }
            student.setName(newName);
        }

        student.setAge(newAge);
        student.setScore(newScore);
    }

    @Override
    public void deleteStudent(int id) throws StudentNotFoundException {
        Student student = getStudentById(id);
        studentList.remove(student);
    }

    @Override
    public double calculateAverageScore() {
        if (studentList.isEmpty()) return 0.0;
        double totalScore = 0.0;
        for (Student student : studentList) { totalScore += student.getScore(); }
        return totalScore / studentList.size();
    }
}

// 自定义异常类
class StudentNotFoundException extends Exception { public StudentNotFoundException(String message){ super(message); } }
class InvalidStudentException extends Exception { public InvalidStudentException(String message){ super(message); } }