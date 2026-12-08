package com.ensa.labs.recherche.bean;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

/** Pages of a lab on social networks; each link is optional. */
@Getter
@Setter
@Embeddable
public class SocialLinks {
    @Column(name = "social_facebook", length = 500)
    private String facebook;

    @Column(name = "social_linkedin", length = 500)
    private String linkedin;

    @Column(name = "social_x", length = 500)
    private String x;

    @Column(name = "social_youtube", length = 500)
    private String youtube;

    @Column(name = "social_instagram", length = 500)
    private String instagram;

    public SocialLinks() {
    }

    public SocialLinks(String facebook, String linkedin, String x, String youtube, String instagram) {
        this.facebook = facebook;
        this.linkedin = linkedin;
        this.x = x;
        this.youtube = youtube;
        this.instagram = instagram;
    }
}
