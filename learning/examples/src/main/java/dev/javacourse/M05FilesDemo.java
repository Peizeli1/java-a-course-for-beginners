package dev.javacourse;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** 第 17～20 课：资源管理、UTF-8 文件、输入校验与确定性运行。 */
public final class M05FilesDemo {
    record ImportResult(int imported, List<String> errors) {
    }

    private M05FilesDemo() {
    }

    static int parseScoreLine(String line) {
        String[] fields = line.split(",", -1);
        if (fields.length != 2 || fields[0].isBlank()) {
            throw new IllegalArgumentException("需要姓名和成绩");
        }
        try {
            int score = Integer.parseInt(fields[1].strip());
            if (score < 0 || score > 100) {
                throw new IllegalArgumentException("分数必须在 0～100");
            }
            return score;
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("分数为整数", error);
        }
    }

    static ImportResult importScores(Path file) {
        int imported = 0;
        java.util.ArrayList<String> errors = new java.util.ArrayList<>();
        try (var lines = Files.lines(file, StandardCharsets.UTF_8)) {
            var iterator = lines.iterator();
            int lineNumber = 0;
            while (iterator.hasNext()) {
                String line = iterator.next();
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    parseScoreLine(line);
                    imported++;
                } catch (IllegalArgumentException error) {
                    errors.add("第 " + lineNumber + " 行：" + error.getMessage());
                }
            }
        } catch (IOException error) {
            throw new UncheckedIOException("无法读取成绩文件", error);
        }
        return new ImportResult(imported, List.copyOf(errors));
    }

    public static void main(String[] args) {
        try {
            Path directory = Files.createTempDirectory("java-course-");
            Path file = directory.resolve("scores.csv");
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                writer.write("Ada,90\nLin,81\nBob,not-a-number\n");
            }
            System.out.println(importScores(file));
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }
}
