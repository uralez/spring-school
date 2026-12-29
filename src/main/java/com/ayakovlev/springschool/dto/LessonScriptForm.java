package com.ayakovlev.springschool.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LessonScriptForm {

    private String objectives;
    private String whyLearn;
    private String scriptWarmup;
    private String scriptHook;
    private String scriptExplain;
    private String scriptPractice;
    private String scriptConclusion;
    private Integer minWarmup;
    private Integer minHook;
    private Integer minExplain;
    private Integer minPractice;
    private Integer minConclusion;
    private String materials;
}