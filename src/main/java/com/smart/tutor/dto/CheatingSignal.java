package com.smart.tutor.dto;

import java.util.List;

public class CheatingSignal {

    private boolean suspicious;
    private List<String> reasons;

    public CheatingSignal() {}

    public CheatingSignal(boolean suspicious, List<String> reasons) {
        this.suspicious = suspicious;
        this.reasons = reasons;
    }

    public boolean isSuspicious() { return suspicious; }
    public void setSuspicious(boolean suspicious) { this.suspicious = suspicious; }

    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }
}
