package com.stock.agent.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentRequest implements Serializable {
    private String requestId;
    private String agentId;
    private AgentType agentType;
    private String task;
    private Map<String, Object> parameters;
    private Integer priority;
    private Long timeoutMs;
}
