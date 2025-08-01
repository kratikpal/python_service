package com.compiler.python.controller;

import com.compiler.python.dto.CodeRequest;
import com.compiler.python.service.PythonCompilerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PythonCompilerController {
    private final PythonCompilerService pythonCompilerService;

    public PythonCompilerController(PythonCompilerService pythonCompilerService) {
        this.pythonCompilerService = pythonCompilerService;
    }

    @PostMapping("/compile")
    public ResponseEntity<?> compileCode(@RequestBody CodeRequest request) {
        return pythonCompilerService.compileCode(request);
    }
}
