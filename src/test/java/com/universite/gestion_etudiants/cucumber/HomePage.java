package com.universite.gestion_etudiants.cucumber;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import java.util.List;

public class HomePage {

    private final WebDriver driver;

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public void ouvrir(String url) {
        driver.get(url);
    }

    public void ajouter(String nom, String email) {
        if (!nom.isEmpty()) {
            driver.findElement(By.id("nom")).sendKeys(nom);
        }

        if (!email.isEmpty()) {
            driver.findElement(By.id("email")).sendKeys(email);
        }

        driver.findElement(By.id("ajouter")).click();
    }

    public List<String> noms() {
        return driver.findElements(By.cssSelector("#liste .etudiant"))
                .stream()
                .map(element -> element.getText())
                .toList();
    }

    public String message() {
        return driver.findElement(By.id("message")).getText();
    }

    public void recharger() {
        driver.navigate().refresh();
    }
}