
package model;

public class VeteranQuarters extends Room {

    private boolean assistanceUsed;

    public VeteranQuarters() {
        super(
                "Veteran Quarters",
                GameConfig.VETERAN_QUARTERS_CREW,
                GameConfig.VETERAN_QUARTERS_PROTECTION
        );

        this.assistanceUsed = false;
    }

    @Override
    protected void resetAdditionalState() {
        assistanceUsed = false;
    }

    public void requestAssistance() {
        if (isAssistanceUsed() || getStatus() == RoomStatus.BREACHED) {
            return;
        }

        applyProtection(GameConfig.VETERAN_ASSISTANCE_BONUS);
        setAssistanceUsed(true);
    }

    public boolean isAssistanceUsed() {
        return assistanceUsed;
    }

    public void setAssistanceUsed(boolean assistanceUsed) {
        this.assistanceUsed = assistanceUsed;
    }
}