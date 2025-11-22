package shopstray.wtf.commands.impl;

import shopstray.wtf.Naven;
import shopstray.wtf.commands.Command;
import shopstray.wtf.commands.CommandInfo;

@CommandInfo(
        name = "save",
        description = "Save config.",
        aliases = {"e"}
)
public class CommandSave extends Command {

    @Override
    public void onCommand(String[] var1) {
        Naven.getInstance().getFileManager().save();
    }

    @Override
    public String[] onTab(String[] var1) {
        return new String[0];
    }
}
