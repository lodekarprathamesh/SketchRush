export interface Player {
    id: string;
    username: string;
    playerType: "GUEST" | "REGISTERED";
    createdAt: string;
}

export interface GuestPlayerRequest {
    username: string;
}