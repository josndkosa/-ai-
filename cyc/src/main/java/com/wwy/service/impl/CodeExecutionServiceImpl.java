package com.wwy.service.impl;

import com.wwy.dto.CodeExecuteRequest;
import com.wwy.dto.CodeExecuteResponse;
import com.wwy.enums.ProgramLanguage;
import com.wwy.service.CodeExecutionService;
import org.springframework.stereotype.Service;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class CodeExecutionServiceImpl implements CodeExecutionService {

    private final Map<String, Process> runningProcesses = new ConcurrentHashMap<>();
    private final Map<String, StringBuilder> processOutputs = new ConcurrentHashMap<>();

    @Override
    public CodeExecuteResponse executeCode(CodeExecuteRequest request) {
        String fileName = createSourceFile(request);
        if (fileName == null) {
            return buildErrorResponse("创建源文件失败");
        }

        // HTML不需要编译直接运行
        if (request.getLanguage() != ProgramLanguage.HTML) {
            try {
            boolean compileSuccess = compileCode(fileName, request.getLanguage());
            if (!compileSuccess) {
                return buildErrorResponse("编译失败");
                }
            } catch (RuntimeException e) {
                // 捕获编译错误并返回具体的错误信息
                return buildErrorResponse(e.getMessage());
            }
        }

        return runCode(fileName, request);
    }

    @Override
    public CodeExecuteResponse sendInput(String executionId, String input) {
        Process process = runningProcesses.get(executionId);
        if (process == null) {
            return buildErrorResponse("执行会话已结束");
        }
        try {
            OutputStreamWriter writer = new OutputStreamWriter(process.getOutputStream());
            writer.write(input + "\n");
            writer.flush();

            // 等待一小段时间收集输出
            Thread.sleep(200);

            String output = processOutputs.get(executionId).toString();
            boolean alive = process.isAlive();
            if (!alive) {
                runningProcesses.remove(executionId);
                processOutputs.remove(executionId);
            }
            return CodeExecuteResponse.builder()
                    .success(true)
                    .output(output)
                    .requiresInput(alive)
                    .executionId(executionId)
                    .build();
        } catch (Exception e) {
            runningProcesses.remove(executionId);
            processOutputs.remove(executionId);
            return buildErrorResponse("处理输入错误: " + e.getMessage());
        }
    }

    private CodeExecuteResponse buildErrorResponse(String error) {
        return CodeExecuteResponse.builder()
                .success(false)
                .error(error)
                .build();
    }

    @Override
    public List<Map<String, String>> getSupportedLanguages() {
        return Arrays.asList(
            createLangMap("Java", "17"),
            createLangMap("Python", "3.9"),
            createLangMap("C++", "17"),
            createLangMap("JavaScript", "ES6+"),
            createLangMap("HTML", "5")
        );
    }

    private Map<String, String> createLangMap(String name, String version) {
        Map<String, String> map = new HashMap<>();
        map.put("name", name);
        map.put("version", version);
        return map;
    }

    private String createSourceFile(CodeExecuteRequest request) {
        try {
            Path tempDir = Files.createTempDirectory("code_");
            String fileName = getFileName(request, tempDir);
            String processedCode = processCodeContent(request);

            Files.write(tempDir.resolve(fileName),
                       processedCode.getBytes(StandardCharsets.UTF_8));
            return tempDir.resolve(fileName).toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getFileName(CodeExecuteRequest request, Path tempDir) {
        String extension = getFileExtension(request.getLanguage());
        if (request.getLanguage() == ProgramLanguage.JAVA) {
            return "Main" + extension;
        }
        return "source" + extension;
    }

    private String processCodeContent(CodeExecuteRequest request) {
        if (request.getLanguage() == ProgramLanguage.JAVA) {
            return request.getCode().replaceFirst("class\\s+\\w+", "class Main");
        }
        return request.getCode();
    }

    private boolean compileCode(String fileName, ProgramLanguage language) {
        switch (language) {
            case JAVA:
                return compileWithCommand("javac", fileName);
            case CPP:
                Path outputPath = Path.of(fileName).getParent().resolve("a.out");
                return compileWithCommand("g++", fileName, "-o", outputPath.toString());
            default:
                return true; // 解释型语言和HTML不编译
        }
    }

    private boolean compileWithCommand(String... command) {
        try {
            Process process = new ProcessBuilder(command).start();

            // 读取编译错误信息
            String errorOutput = new BufferedReader(
                new InputStreamReader(process.getErrorStream()))
                .lines().collect(Collectors.joining("\n"));

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.err.println("编译错误: " + errorOutput);
                // 抛出异常，将编译错误信息传递给调用者
                throw new RuntimeException(errorOutput);
            }
            return true;
        } catch (Exception e) {
            System.err.println("编译异常: " + e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    private CodeExecuteResponse runCode(String fileName, CodeExecuteRequest request) {
        try {
            if (request.getLanguage() == ProgramLanguage.HTML) {
                return handleHtmlExecution(fileName);
            }

            Process process = buildProcess(request.getLanguage(), fileName).start();
            String executionId = UUID.randomUUID().toString();
            runningProcesses.put(executionId, process);
            processOutputs.put(executionId, new StringBuilder());

            // 启动异步读取输出线程
            startOutputReader(executionId, process);

            // 等待最多300ms，看进程是否已经结束
            long start = System.currentTimeMillis();
            while (process.isAlive() && System.currentTimeMillis() - start < 300) {
                Thread.sleep(10);
            }

            String output = processOutputs.get(executionId).toString();
            boolean alive = process.isAlive();

            if (!alive) {
                // 进程已结束，清理资源
                runningProcesses.remove(executionId);
                processOutputs.remove(executionId);
            }

            return CodeExecuteResponse.builder()
                    .success(true)
                    .output(output)
                    .requiresInput(alive)
                    .executionId(executionId)
                    .executionTime(0L)
                    .memoryUsage(getMemoryUsage())
                    .build();
        } catch (Exception e) {
            return buildErrorResponse("运行错误: " + e.getMessage());
        }
    }

    private void startOutputReader(String executionId, Process process) {
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    final String currentLine = line;
                    processOutputs.computeIfPresent(executionId, (key, sb) -> {
                        if (sb.length() > 0) sb.append("\n");
                        sb.append(currentLine);
                        return sb;
                    });
                }
            } catch (IOException e) {
                System.err.println("Error reading process output: " + e.getMessage());
            }
        }).start();
    }

    private boolean isWaitingForInput(Process process) {
        try {
            // 检查进程是否在等待输入
            return process.isAlive() && process.getInputStream().available() == 0;
        } catch (IOException e) {
            return false;
        }
    }

    private CodeExecuteResponse handleHtmlExecution(String fileName) throws IOException {
        String htmlContent = Files.readString(Path.of(fileName), StandardCharsets.UTF_8);
        return CodeExecuteResponse.builder()
                .success(true)
                .output(htmlContent)
                .executionTime(0L)
                .memoryUsage("N/A")
                .build();
    }

    private ProcessBuilder buildProcess(ProgramLanguage language, String fileName) {
        switch (language) {
            case PYTHON:
                return new ProcessBuilder("python3", fileName);
            case JAVASCRIPT:
                return new ProcessBuilder("node", fileName);
            case CPP:
                Path exePath = Path.of(fileName).getParent().resolve("a.out");
                setExecutablePermission(exePath);
                return new ProcessBuilder(exePath.toString());
            case JAVA:
                return new ProcessBuilder("java", "-cp",
                    Path.of(fileName).getParent().toString(), "Main");
            default:
                throw new IllegalArgumentException("Unsupported language");
        }
    }

    private void setExecutablePermission(Path exePath) {
        try {
            File exeFile = exePath.toFile();
            if (!exeFile.setExecutable(true)) {
                System.err.println("设置可执行权限失败: " + exePath);
            }
        } catch (SecurityException e) {
            System.err.println("权限错误: " + e.getMessage());
        }
    }

    private String readProcessOutput(Process process) throws IOException {
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }
        return output.toString();
    }

    private String readProcessError(Process process) throws IOException {
        StringBuilder error = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getErrorStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                error.append(line).append("\n");
            }
        }
        return error.toString();
    }

    private String getFileExtension(ProgramLanguage language) {
        switch (language) {
            case JAVA:    return ".java";
            case PYTHON:  return ".py";
            case CPP:     return ".cpp";
            case JAVASCRIPT: return ".js";
            case HTML:    return ".html";
            default:      return ".txt";
        }
    }

    private String getMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        return formatSize(usedMemory);
    }

    private String formatSize(long size) {
        String[] units = {"B", "KB", "MB", "GB"};
        int unitIndex = 0;
        double sizeInUnit = size;

        while (sizeInUnit > 1024 && unitIndex < units.length - 1) {
            sizeInUnit /= 1024;
            unitIndex++;
        }
        return String.format("%.2f %s", sizeInUnit, units[unitIndex]);
    }
}
