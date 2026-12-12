package com.skyframework.cobbleseasons.core;

import java.util.Locale;

/** Las cuatro estaciones, sin depender de Serene Seasons ni de Fabric Seasons. Código idéntico en 1.20.1 y 1.21.1. */
public enum Season {
	SPRING("spring"),
	SUMMER("summer"),
	AUTUMN("autumn"),
	WINTER("winter");

	private final String id;

	Season(String id) {
		this.id = id;
	}

	public String id() {
		return id;
	}

	/** Acepta "spring", "summer", "autumn"/"fall", "winter" (mayúsculas o no). Devuelve null si no lo reconoce. */
	public static Season fromName(String name) {
		if (name == null) {
			return null;
		}
		String key = name.trim().toLowerCase(Locale.ROOT);
		if (key.equals("fall")) {
			return AUTUMN;
		}
		for (Season season : values()) {
			if (season.id.equals(key)) {
				return season;
			}
		}
		return null;
	}
}
