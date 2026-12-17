package com.universite.gestion_etudiants.cucumber;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Soit;

import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.StaleElementReferenceException;
import java.net.URI;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Value;

public class UiSteps {

    @Value("${local.server.port}")
    private int port;

    private WebDriver driver;
    private HomePage homePage;

    @Before("@ui or @smoke")
    public void ouvrirLeNavigateur() {
        ChromeOptions options = new ChromeOptions();

        if (!"false".equals(System.getProperty("headless"))) {
            options.addArguments("--headless=new");
        }

        options.addArguments(
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--window-size=1280,900");

        if (Boolean.getBoolean("selenium.remote")) {
            try {
                driver = new RemoteWebDriver(
                        URI.create("http://localhost:4444").toURL(),
                        options);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        } else {
            driver = new ChromeDriver(options);
        }
        homePage = new HomePage(driver);
    }

    @After("@ui or @smoke")
    public void fermerLeNavigateur(Scenario scenario) {
        if (driver == null) {
            return;
        }

        if (scenario.isFailed()) {
            byte[] capture = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.BYTES);

            scenario.attach(capture, "image/png", "capture-echec");
        }

        driver.quit();
    }

    @Soit("je suis sur la page d'accueil")
    public void jeSuisSurLaPageDAccueil() {
        homePage.ouvrir(baseUrl());
    }

    @Quand("j'ajoute depuis l'interface l'étudiant {string} avec l'email {string}")
    public void jAjouteDepuisLInterface(String nom, String email) {
        homePage.ajouter(nom, email);
    }

    @Alors("l'étudiant {string} apparaît dans la liste affichée")
    public void lEtudiantApparait(String nom) {
        attendre().until(d ->
                homePage.noms().stream()
                        .anyMatch(texte -> texte.contains(nom)));
    }

    @Alors("le message affiché est {string}")
    public void leMessageAfficheEst(String message) {
        attendre().until(d -> message.equals(homePage.message()));
    }

    @Quand("je recharge la page")
    public void jeRechargeLaPage() {
        homePage.recharger();
    }

    private WebDriverWait attendre() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.ignoring(StaleElementReferenceException.class);
        return wait;
    }

    private String baseUrl() {
        String externe = System.getProperty("app.baseUrl");

        if (externe != null) {
            return externe;
        }

        if (Boolean.getBoolean("selenium.remote")) {
            return "http://host.docker.internal:" + port;
        }

        return "http://localhost:" + port;
    }

    private String nomAjoute;

    @Quand("j'ajoute depuis l'interface un étudiant avec un email unique")
    public void jAjouteUnEtudiantUnique() {
        String suffixe = String.valueOf(System.currentTimeMillis());
        nomAjoute = "Smoke " + suffixe;
        homePage.ajouter(nomAjoute, "smoke" + suffixe + "@univ.ma");
    }

    @Alors("l'étudiant ajouté apparaît dans la liste affichée")
    public void lEtudiantAjouteApparait() {
        lEtudiantApparait(nomAjoute);
    }
}