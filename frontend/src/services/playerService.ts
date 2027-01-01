import type { Player, GuestPlayerRequest } from "../types/player";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL;

// Create a new guest player
export const createGuestPlayer = async (
    request: GuestPlayerRequest
): Promise<Player> => {

    let response: Response;

    try {
        response = await fetch(`${API_BASE_URL}/players/guest`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify(request),
        });

    } catch (error) {

        throw new Error(
            "Unable to connect to the server. Please try again later."
        );
    }

    const data = await response.json();

    if (!response.ok) {
        throw data;
    }

    return data as Player;
};

// Retrieve an existing player using their UUID
export const getPlayerById = async (
    playerId: string
): Promise<Player> => {

    let response: Response;

    try {
        response = await fetch(
            `${API_BASE_URL}/players/${playerId}`
        );

    } catch (error) {
        throw new Error(
            "Unable to connect to the server. Please try again later."
        );
    }

    const data = await response.json();

    if (!response.ok) {
        throw data;
    }

    return data as Player;
};