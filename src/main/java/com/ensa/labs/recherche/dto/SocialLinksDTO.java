package com.ensa.labs.recherche.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Social network pages of a lab: full http(s) addresses, each optional. */
public record SocialLinksDTO(
        @Size(max = 500) @Pattern(regexp = URL) String facebook,
        @Size(max = 500) @Pattern(regexp = URL) String linkedin,
        @Size(max = 500) @Pattern(regexp = URL) String x,
        @Size(max = 500) @Pattern(regexp = URL) String youtube,
        @Size(max = 500) @Pattern(regexp = URL) String instagram
) {
    /** Empty, or an http(s) address without spaces. */
    public static final String URL = "^$|^https?://[^ ]+$";
}
