package com.example.lab5_starter;

import java.io.Serializable;
import java.util.Objects;

/**
 * This class defines a City with a name and province.
 */
public class City implements Comparable<City>, Serializable {

    /** The name of the city. */
    private String name;

    /** The province the city belongs to. */
    private String province;

    /**
     * Empty constructor required for Firestore.
     */
    public City() {}

    /**
     * Constructor for City.
     * @param name The name of the city.
     * @param province The province the city belongs to.
     */
    public City(String name, String province) {
        this.name = name;
        this.province = province;
    }

    /**
     * Returns the province of the city.
     * @return The province name.
     */
    public String getProvince() {
        return province;
    }

    /**
     * Sets the province of the city.
     * @param province The province name to set.
     */
    public void setProvince(String province) {
        this.province = province;
    }

    /**
     * Returns the name of the city.
     * @return The city name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the city.
     * @param name The city name to set.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Compares this city to another city alphabetically by name.
     * @param o The other city to compare to.
     * @return Negative, zero, or positive based on alphabetical order.
     */
    @Override
    public int compareTo(City o) {
        return this.name.compareTo(o.getName());
    }

    /**
     * Checks equality based on city name and province.
     * @param o The object to compare to.
     * @return True if both name and province match.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        City city = (City) o;
        return Objects.equals(name, city.name) &&
                Objects.equals(province, city.province);
    }

    /**
     * Returns hash code based on city name and province.
     * @return The hash code.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, province);
    }
}