package com.compiler.python.service;

import com.compiler.python.dto.CodeRequest;
import com.compiler.python.dto.CodeResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class PythonCompilerService {
    private static final String WORK_DIR = "/tmp/python-compiler/";
    private static final String DOCKER_IMAGE = "python-compiler";

    private String runDockerContainer(String workDir) throws IOException, InterruptedException {
        String command = String.format("docker run --rm -v \"%s:/usr/src/app\" %s",
                new File(workDir).getAbsolutePath(), DOCKER_IMAGE);

        ProcessBuilder processBuilder;
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            processBuilder = new ProcessBuilder("cmd", "/c", command);
        } else {
            processBuilder = new ProcessBuilder("sh", "-c", command);
        }
        processBuilder.directory(new File(workDir));

        Process process = processBuilder.start();
        boolean finished = process.waitFor(30, TimeUnit.SECONDS);

        if (!finished) {
            process.destroyForcibly();
            throw new RuntimeException("Execution timed out");
        }

        if (process.exitValue() != 0) {
            String error = new String(process.getErrorStream().readAllBytes());
            throw new RuntimeException(error);
        }

        return new String(process.getInputStream().readAllBytes());
    }

    private void cleanupFiles(String workDir) {
        try {
            Path path = Paths.get(workDir);
            Files.walk(path)
                    .map(Path::toFile)
                    .forEach(File::delete);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.error("Error cleaning up files in directory {}: {}", workDir, e.getMessage());
        }
    }

    public ResponseEntity<?> compileCode(CodeRequest codeRequest) {

        try {
            Files.createDirectories(Paths.get(WORK_DIR));

            Path codeFile = Paths.get(WORK_DIR + "user_code.py");
            Files.write(codeFile, codeRequest.getCode().getBytes());

            Path inputFile = Paths.get(WORK_DIR + "input.txt");
            Files.write(inputFile, (codeRequest.getInput() != null ? codeRequest.getInput() : "").getBytes());

            String output = runDockerContainer(WORK_DIR);

            CodeResponse response = new CodeResponse();
            response.setOutput(output);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error during code compilation in python: {}", e.getMessage(), e);
            CodeResponse errorResponse = new CodeResponse();
            errorResponse.setError(e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } finally {
            cleanupFiles(WORK_DIR);
        }
    }

}
