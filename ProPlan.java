public class ProPlan extends AIModel
{
    private int availableSlots;

    public ProPlan(String modelName, double price, int parameterCount, String contextWindow, int availableSlots)
    {
        super(modelName, price, parameterCount, contextWindow);
        this.availableSlots = availableSlots;
    }

    public int getAvailableSlots()
    {
        return availableSlots;
    }

    public String addTeamMember(String name)
    {
        if (availableSlots > 0)
        {
            availableSlots--;
            return "\"" + name + "\" has been added to the team. Slots remaining: " + availableSlots + ".";
        }
        else
        {
            return "Unable to add team member. No available slots remaining.";
        }
    }

    public String removeTeamMember(String name)
    {
        availableSlots++;
        return "\"" + name + "\" has been removed from the team. Slots restored to: " + availableSlots + ".";
    }

    @Override
    public String display()
    {
        return super.display() + ", AvailableSlots=" + availableSlots;
    }
}
