import { useEffect, useState } from "react";
import { createGuestPlayer, getPlayerById } from "../services/playerService";
import type { Player } from "../types/player";

function GuestLogin() {

    const [username, setUsername] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [player, setPlayer] = useState<Player | null>(null);

    useEffect(() => {

    const restoreSession = async () => {

        const savedPlayerId = localStorage.getItem(
            "sketchrush_player_id"
        );

        if (!savedPlayerId) {
            return;
        }

        try {
            setLoading(true);

            const existingPlayer = await getPlayerById(
                savedPlayerId
            );

            setPlayer(existingPlayer);

        } catch (err: any) {

            // Player does not exist anymore
            if (err?.status === 404) {
                localStorage.removeItem("sketchrush_player_id");
            } else {
                // Keep the UUID if backend is unavailable
                setError(
                    err?.message ||
                    "Unable to restore your session."
                );
            }

        } finally {
            setLoading(false);
        }
    };

    restoreSession();

    }, []);

    const handleGuestLogin = async () => {

        setError("");
        setPlayer(null);

        try {
            setLoading(true);

            const createdPlayer = await createGuestPlayer({
                username: username,
            });

            // Save player UUID in browser storage
            localStorage.setItem(
                "sketchrush_player_id",
                createdPlayer.id
            );

            setPlayer(createdPlayer);

            console.log("Guest player created:", createdPlayer);

        } catch (err: any) {

            const errorData = err;

            if (err instanceof Error) {
                setError(err.message);
            } else if (errorData?.fieldErrors?.username) {
                setError(errorData.fieldErrors.username);
            } else {
                setError(
                    errorData?.message || "Something went wrong."
                );
            }

        } finally {
            setLoading(false);
        }
    };

    const handleLogout = () => {
        localStorage.removeItem("sketchrush_player_id");

        setPlayer(null);
        setUsername("");
        setError("");
    };

    return (
        <div>
            <h1>SketchRush</h1>

            <h2>Enter the game!</h2>

            <input
                type="text"
                placeholder="Enter your username"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
            />

            <button
                onClick={handleGuestLogin}
                disabled={loading}
            >
                {loading ? "Creating Player..." : "Play as Guest"}
            </button>

            {error && (
                <p style={{ color: "red" }}>
                    {error}
                </p>
            )}

            {player && (
    <>
        <div>
            <h3>Welcome, {player.username}!</h3>
            <p>Player ID: {player.id}</p>
            <p>Player Type: {player.playerType}</p>
        </div>

        <button onClick={handleLogout}>
            Logout
        </button>
    </>
)}
        </div>
    );
}

export default GuestLogin;