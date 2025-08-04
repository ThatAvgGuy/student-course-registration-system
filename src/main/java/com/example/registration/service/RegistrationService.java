package com.example.registration.service;

import com.example.registration.model.Student;
import com.example.registration.model.Course;
import com.example.registration.model.RegistrationRecord;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.time.*;
import java.util.*;

public class RegistrationService {
    private static final String STUDENTS_FILE = "data/students.json";
    private static final String COURSES_FILE = "data/courses.json";
    private static final String REG_FILE = "data/registrations.json";
    private static final Gson gson = new Gson();

    public static List<Student> loadStudents() throws IOException {
        ensureFile(STUDENTS_FILE, "[]");
        try (Reader r = Files.newBufferedReader(Paths.get(STUDENTS_FILE))) {
            Type t = new TypeToken<List<Student>>() {}.getType();
            List<Student> list = gson.fromJson(r, t);
            return list != null ? list : new ArrayList<>();
        }
    }

    public static List<Course> loadCourses() throws IOException {
        ensureFile(COURSES_FILE, "[]");
        try (Reader r = Files.newBufferedReader(Paths.get(COURSES_FILE))) {
            Type t = new TypeToken<List<Course>>() {}.getType();
            List<Course> list = gson.fromJson(r, t);
            return list != null ? list : new ArrayList<>();
        }
    }

    public static Map<String, List<RegistrationRecord>> loadRegistrations() throws IOException {
        ensureFile(REG_FILE, "{}");
        try (Reader r = Files.newBufferedReader(Paths.get(REG_FILE))) {
            Type t = new TypeToken<Map<String, List<RegistrationRecord>>>() {}.getType();
            Map<String, List<RegistrationRecord>> map = gson.fromJson(r, t);
            return map != null ? map : new HashMap<>();
        }
    }

    public static void saveStudents(List<Student> students) throws IOException {
        writeJson(STUDENTS_FILE, students);
    }

    public static void saveRegistrations(Map<String, List<RegistrationRecord>> regs) throws IOException {
        writeJson(REG_FILE, regs);
    }

    private static void writeJson(String path, Object obj) throws IOException {
        try (Writer w = Files.newBufferedWriter(Paths.get(path))) {
            gson.toJson(obj, w);
        }
    }

    private static void ensureFile(String path, String defaultContent) throws IOException {
        Path p = Paths.get(path);
        if (Files.notExists(p)) {
            Path parent = p.getParent();
            if (parent != null && Files.notExists(parent)) {
                Files.createDirectories(parent);
            }
            Files.writeString(p, defaultContent);
        }
    }

    // Utility: get registration counts per month for last N months
    public static Map<String, Long> getMonthlyRegistrationCounts(String studentId, int monthsBack) throws IOException {
        Map<String, List<RegistrationRecord>> regs = loadRegistrations();
        List<RegistrationRecord> recs = regs.getOrDefault(studentId, List.of());
        Map<YearMonth, Long> counts = new LinkedHashMap<>();
        YearMonth now = YearMonth.from(LocalDate.now());
        for (int i = monthsBack -1; i >=0; i--) {
            YearMonth ym = now.minusMonths(i);
            counts.put(ym, 0L);
        }
        for (RegistrationRecord r : recs) {
            try {
                YearMonth ym = YearMonth.from(LocalDate.parse(r.getRegisteredAt()).withDayOfMonth(1));
                if (counts.containsKey(ym)) {
                    counts.put(ym, counts.get(ym) + 1);
                }
            } catch (Exception ignored) {}
        }
        Map<String, Long> formatted = new LinkedHashMap<>();
        counts.forEach((ym, v) -> formatted.put(ym.toString(), v));
        return formatted;
    }
}
