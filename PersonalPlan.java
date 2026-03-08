public class PersonalPlan extends AIModel
{
    private int monthlyPrompts;

    public PersonalPlan(String modelName, double price, int parameterCount, String contextWindow, int monthlyPrompts)
    {
        super(modelName, price, parameterCount, contextWindow);
        this.monthlyPrompts = monthlyPrompts;
    }

    public int getMonthlyPrompts()
    {
        return monthlyPrompts;
    }

    public String purchasePrompts(int morePrompts)
    {
        if (morePrompts < 0)
        {
            return "Error: Cannot purchase a negative number of prompts.";
        }
        monthlyPrompts += morePrompts;
        return "Purchased " + morePrompts + " prompts successfully. Current balance: " + monthlyPrompts + " prompts.";
    }

    public String enterPrompt(String promptText, int expectedTokens)
    {
        if (monthlyPrompts > 0)
        {
            monthlyPrompts--;
            return "Prompt accepted.\nContent: \"" + promptText + "\"\nTokens used: " + expectedTokens + "\nRemaining prompts: " + monthlyPrompts;
        }
        else
        {
            return "Prompt quota exhausted. Upgrade to Pro Plan or purchase additional prompts.";
        }
    }

    @Override
    public String display()
    {
        return super.display() + ", PromptsLeft=" + monthlyPrompts;
    }
}
