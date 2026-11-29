/* 
 * Copyright 2009 Davide Casciato, Sandra Reich, Johannes Wettinger
 * 
 * This file is part of Resi.
 *
 * Resi is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Resi is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Resi. If not, see <http://www.gnu.org/licenses/>.
 */
package org.revager.gui.actions.attendee;

import static org.revager.app.model.Data.translate;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.JOptionPane;
import javax.xml.datatype.Duration;

import org.revager.app.Application;
import org.revager.app.model.schema.Attendee;
import org.revager.app.model.schema.Protocol;
import org.revager.gui.UI;
import org.revager.gui.findings_list.AddAttToFLPopupWindow;
import org.revager.tools.GUITools;

/**
 * The Class AddAttToProtAction.
 */
@SuppressWarnings("serial")
public class AddAttToProtAction extends AbstractAction {

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
	 */
	@Override
	public void actionPerformed(ActionEvent arg0) {
		AddAttToFLPopupWindow popup = new AddAttToFLPopupWindow(UI.getInstance().getProtocolFrame(), translate("Add Attendee"),
				false);
		popup.setVisible(true);

		if (popup.getButtonClicked() == AddAttToFLPopupWindow.ButtonClicked.OK) {
			Duration dur = popup.getDuration();

			Attendee localAtt = new Attendee();
			localAtt.setName(popup.getAttName());
			localAtt.setAspects(null);
			if (popup.getAttContact() != null)
				localAtt.setContact(popup.getAttContact());
			else
				localAtt.setContact("");
			localAtt.setRole(popup.getAttRole());
			Protocol prot = UI.getInstance().getProtocolFrame().getCurrentProt();

			try {
				Attendee newAtt = Application.getInstance().getAttendeeMgmt().addAttendee(localAtt);

				/*
				 * addAttendee() returns null if the attendee already exists.
				 * Before, null was passed on and the program crashed with a
				 * NullPointerException.
				 */
				if (newAtt == null) {
					JOptionPane.showMessageDialog(UI.getInstance().getProtocolFrame(), GUITools.getMessagePane(translate(
							"There is an attendee with the given information already existing. Please change the name, the contact information or the role of the attendee you would like to add.")),
							translate("Error"), JOptionPane.ERROR_MESSAGE);

					return;
				}

				Application.getInstance().getProtocolMgmt().addAttendee(newAtt, dur, prot);
			} catch (IllegalArgumentException e) {
				JOptionPane.showMessageDialog(UI.getInstance().getProtocolFrame(),
						GUITools.getMessagePane(translate("The attendee could not be saved:") + " " + e.getMessage()),
						translate("Error"), JOptionPane.ERROR_MESSAGE);

				return;
			}

			UI.getInstance().getProtocolFrame().getPatm().setProtocol(prot);
			UI.getInstance().getProtocolFrame().getPatm().fireTableDataChanged();
			UI.getInstance().getProtocolFrame().updateAttButtons();

		}

	}

}
