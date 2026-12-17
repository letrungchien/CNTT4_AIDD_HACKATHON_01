package com.pawcare.dto;

import com.fasterxml.jackson.databind.JsonNode;

public record RescheduleRequest(JsonNode newDate) {}
