package com.sample;

import java.util.List;

public class Question {
    public String id;
    public String type;
    public List<String> options;

    public boolean isMulti() {
        return "multi".equals(type);
    }
}