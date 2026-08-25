package com.ddsi.logistica.dto;

import java.util.ArrayList;

public class OptimizadaDTO {

    private ArrayList<Route> routes;

    public OptimizadaDTO() {
    }

    public ArrayList<Route> getRoutes() {
        return routes;
    }

    public void setRoutes(ArrayList<Route> routes) {
        this.routes = routes;
    }

    public static class Route {

        private ArrayList<Step> steps;

        public Route() {
        }

        public ArrayList<Step> getSteps() {
            return steps;
        }

        public void setSteps(ArrayList<Step> steps) {
            this.steps = steps;
        }
    }

    public static class Step {

        private String type;
        private Integer id;

        public Step() {
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }
    }
}