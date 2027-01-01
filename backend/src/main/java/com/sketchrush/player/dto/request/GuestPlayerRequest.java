package com.sketchrush.player.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

//We're using a Java record because this is a simple request object that only needs to carry data.
public record GuestPlayerRequest(

        @NotBlank(message = "Username cannot be empty")
        @Size(min = 3, max = 30,
                message = "Username must be between 3 and 30 characters")
        String username

) {
}
