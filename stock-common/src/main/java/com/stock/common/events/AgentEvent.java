package com.stock.common.events;

import com.stock.common.enums.AgentType;
import com.stock.common.enums.TaskState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentEvent {
    private String eventId;
    private String pipelineId;
    private AgentType agentType;
    private TaskState previousState;
    private TaskState currentState;
    private String message;
    private LocalDateTime timestamp;
    private Object metadata;
}
