package com.smart.tutor.workflow.automation;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AutomationEngine {

    private final Map<String, AutomationRule> rules = new ConcurrentHashMap<>();

    public void register(AutomationRule automationRule) {
        rules.put(automationRule.ruleName(), automationRule);
    }

    public void trigger(String ruleName) {
        AutomationRule rule = rules.get(ruleName);
        if (rule != null) {
            rule.action().run();
        }
    }

    public List<AutomationRule> allRules() {
        return List.copyOf(rules.values());
    }
}
