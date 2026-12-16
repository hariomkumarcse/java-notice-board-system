package com.hariom.noticeboard.model;
/** Ordered by sensitivity. A member may read a notice only if clearance >= classification. */
public enum Classification {
    PUBLIC("Public"), INTERNAL("Internal"), CONFIDENTIAL("Confidential"), TOP_SECRET("Top secret");
    private final String label;
    Classification(String label) { this.label = label; }
    public String getLabel() { return label; }
    public boolean isSensitive() { return this.ordinal() >= CONFIDENTIAL.ordinal(); }
}
