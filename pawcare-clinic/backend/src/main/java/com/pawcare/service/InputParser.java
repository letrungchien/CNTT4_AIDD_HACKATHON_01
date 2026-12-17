package com.pawcare.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.pawcare.exception.ApiException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;

/** Strict validation helpers: every invalid value becomes a 400 ApiException. */
public final class InputParser {
  private static final Pattern DATE_SHAPE = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
  private static final DateTimeFormatter STRICT_DATE =
      DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

  private InputParser() {}

  public static boolean isMissing(JsonNode node) {
    return node == null || node.isNull();
  }

  public static String requireText(JsonNode node, String field) {
    if (isMissing(node) || !node.isTextual() || node.asText().trim().isEmpty()) {
      throw badRequest(field + " is required and must be a non-empty string");
    }
    return node.asText().trim();
  }

  public static LocalDate parseStrictDate(String raw, String field) {
    if (raw == null || raw.isBlank()) {
      throw badRequest(field + " is required (YYYY-MM-DD)");
    }
    String value = raw.trim();
    if (!DATE_SHAPE.matcher(value).matches()) {
      throw badRequest(field + " must use format YYYY-MM-DD");
    }
    try {
      return LocalDate.parse(value, STRICT_DATE);
    } catch (DateTimeParseException ex) {
      throw badRequest(field + " is not a valid calendar date");
    }
  }

  public static LocalDate parseStrictDate(JsonNode node, String field) {
    if (isMissing(node) || !node.isTextual()) {
      throw badRequest(field + " is required (YYYY-MM-DD)");
    }
    return parseStrictDate(node.asText(), field);
  }

  public static int requireIntInRange(JsonNode node, String field, int min, int max) {
    if (isMissing(node) || !node.isIntegralNumber() || !node.canConvertToInt()) {
      throw badRequest(field + " must be an integer from " + min + " to " + max);
    }
    int value = node.asInt();
    if (value < min || value > max) {
      throw badRequest(field + " must be an integer from " + min + " to " + max);
    }
    return value;
  }

  public static ApiException badRequest(String message) {
    return new ApiException(HttpStatus.BAD_REQUEST, message);
  }
}
