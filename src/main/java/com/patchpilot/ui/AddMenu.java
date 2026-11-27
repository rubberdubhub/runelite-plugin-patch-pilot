package com.patchpilot.ui;

import com.patchpilot.data.PatchType;
import com.patchpilot.setup.RunProfile;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

class AddMenu extends JPanel
{
	AddMenu(RunsTab tab, RunProfile run)
	{
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);

		add(Kit.viewHeader(() -> tab.showEditor(run.getId()), "Add"));
		add(Box.createVerticalStrut(Kit.GAP_SMALL));

		for (PatchType type : PatchType.values())
		{
			boolean any = !run.patchesToAdd(type).isEmpty();
			ListRow row = Kit.row(tab.patchPicture(type), type.getDisplayName(), "", chevron(any));
			row.pinActions();
			row.onClick(() -> tab.showAddPatches(run.getId(), type));
			row.setEnabled(any);
			add(row);
			add(Box.createVerticalStrut(Kit.GAP_SMALL));
		}

		ListRow bank = Kit.row(tab.bankPicture(), "Bank", "", chevron(true));
		bank.pinActions();
		bank.onClick(() -> tab.showBankPicker(run.getId()));
		add(bank);
	}

	private static JComponent chevron(boolean shown)
	{
		JLabel label = Kit.chevron();
		if (!shown)
		{
			label.setIcon(null);
		}
		return label;
	}
}
