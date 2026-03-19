package org.aarabdh.urlshortener.service;

import org.aarabdh.urlshortener.sql.URLDao;
import org.aarabdh.urlshortener.sql.domain.URL;
import org.aarabdh.urlshortener.util.Base62Encode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class URLService {

    @Autowired
    private URLDao URLDao;

    @Transactional
    public String saveAndReturnShortCode(String originalURL) {
        String existingShortCode = getShortCodeIfAlreadyExists(originalURL);
        if (existingShortCode != null) {
            return existingShortCode;
        }
        URL urlToBeSavedAgain = saveWithoutShortCode(originalURL);
        if (urlToBeSavedAgain == null) {
            throw new RuntimeException("Problem with generating ");
        }
        String shortCode = createShortCode(urlToBeSavedAgain.getId());
        urlToBeSavedAgain.setShortCode(shortCode);
        return updateShortCode(urlToBeSavedAgain);
    }

    public String getOriginalUrlFromShortCode(String shortCode) {
        Optional<URL> response = URLDao.findByShortCode(shortCode);
        if (response.isPresent()) {
            registerClickOnURL(response.get());
            return response.get().getOriginalUrl();
        } else {
            return null;
        }
    }

    private static String createShortCode(Long id) {
        return Base62Encode.encodeNumber(id);
    }

    private URL saveWithoutShortCode(String originalURL) {
        URL url = new URL();
        url.setOriginalUrl(originalURL);
        url.setCreatedAt(LocalDateTime.now());
        url.setClickCount(0L);

        try {
            return URLDao.saveAndFlush(url);
        } catch (Exception ex) {
            return null;
        }
    }

    private String getShortCodeIfAlreadyExists(String originalURL) {
        Optional<URL> response = URLDao.findByOriginalUrl(originalURL);
        return response.map(URL::getShortCode).orElse(null);
    }

    private String updateShortCode(URL url) {
        try {
            return URLDao.saveAndFlush(url).getShortCode();
        } catch (Exception ex) {
            return null;
        }
    }

    private void registerClickOnURL(URL url) {
        URLDao.incrementClickCount(url.getId());
    }
}
