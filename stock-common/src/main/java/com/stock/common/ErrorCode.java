package com.stock.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorCode {
    private int code;
    private String message;
    private String description;

    public static final ErrorCode SUCCESS = new ErrorCode(200, "Success", "Operation completed successfully");
    public static final ErrorCode BAD_REQUEST = new ErrorCode(400, "Bad Request", "Invalid request parameters");
    public static final ErrorCode UNAUTHORIZED = new ErrorCode(401, "Unauthorized", "Authentication required");
    public static final ErrorCode FORBIDDEN = new ErrorCode(403, "Forbidden", "Access denied");
    public static final ErrorCode NOT_FOUND = new ErrorCode(404, "Not Found", "Resource not found");
    public static final ErrorCode INTERNAL_ERROR = new ErrorCode(500, "Internal Server Error", "An unexpected error occurred");
    public static final ErrorCode SERVICE_UNAVAILABLE = new ErrorCode(503, "Service Unavailable", "Service temporarily unavailable");

    public static final ErrorCode AGENT_NOT_FOUND = new ErrorCode(1001, "Agent Not Found", "The specified agent does not exist");
    public static final ErrorCode AGENT_TIMEOUT = new ErrorCode(1002, "Agent Timeout", "Agent execution timeout");
    public static final ErrorCode LLM_ERROR = new ErrorCode(2001, "LLM Error", "Large language model error");
    public static final ErrorCode DATA_NOT_FOUND = new ErrorCode(3001, "Data Not Found", "Stock data not found");
    public static final ErrorCode REPORT_GENERATION_ERROR = new ErrorCode(4001, "Report Generation Error", "Failed to generate report");
}
