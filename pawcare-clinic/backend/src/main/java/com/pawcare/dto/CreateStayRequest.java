package com.pawcare.dto;

import com.fasterxml.jackson.databind.JsonNode;

/** Raw request fields; types are validated in the service so every bad value maps to 400. */
public record CreateStayRequest(JsonNode petName, JsonNode ownerName, JsonNode kennelType, JsonNode checkInDate, JsonNode nights) {}
