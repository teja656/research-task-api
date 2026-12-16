package dev.researchtask.api;

import java.time.LocalDate;

record TaskView(Long id, String title, String description, Status status, LocalDate dueDate) {}
