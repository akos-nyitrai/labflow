package com.akosnyitrai.labflow.exception;

public class SampleNotFoundException extends RuntimeException {
    public SampleNotFoundException(Long id) {
        super(
                "Sample with ID " + id + " was not found."
        );
    }
}
