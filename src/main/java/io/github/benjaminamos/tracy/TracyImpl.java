package io.github.benjaminamos.tracy;

public class TracyImpl extends Tracy {

    private static Side CurrentSide = Side.ALL;

    public static void setSize(Side side) {
        CurrentSide = side;
    }

    public static void setClient() {
        CurrentSide = Side.CLIENT;
    }

    public static void setServer() {
        CurrentSide = Side.SERVER;
    }

    public static void setAll() {
        CurrentSide = Side.ALL;
    }

    public static Tracy.ZoneContext zoneBeginSide(Side side, long sourceLocation, int active) {
        if(!isCurrentSide(side)) return Tracy.NULL;
        return Tracy.zoneBeginSafe(sourceLocation, active);
    }

    public static void zoneEndSide(Side side, Tracy.ZoneContext zoneContext) {
        if(!isCurrentSide(side)) return;
        Tracy.zoneEndSafe(zoneContext);
    }

    public static Tracy.ZoneContext zonePush(long sourceLocation, int active) {
        return zonePush(CurrentSide, sourceLocation, active);
    }

    public static Tracy.ZoneContext zonePush(Side side, long sourceLocation, int active) {
        if(!isCurrentSide(side)) return Tracy.NULL;
        return Tracy.zoneSafePush(sourceLocation, active);
    }

    public static void zonePop() {
        zonePop(CurrentSide);
    }

    public static void zonePop(Side side) {
        if(!isCurrentSide(side)) return;
        Tracy.zoneSafePop();
    }

    public static boolean isCurrentSide(Side side) {
        return (CurrentSide.isClient && side.isClient) || (CurrentSide.isServer && side.isServer);
    }

    public enum Side {
        CLIENT(true, false),
        SERVER(false, true),
        ALL(true, true);

        public final boolean isClient;
        public final boolean isServer;

        Side(boolean isClient, boolean isServer) {
            this.isServer = isServer;
            this.isClient = isClient;
        }
    }
}
