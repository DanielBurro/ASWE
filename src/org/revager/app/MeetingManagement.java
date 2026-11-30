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
package org.revager.app;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Objects;

import org.revager.app.comparators.ProtocolComparator;
import org.revager.app.model.Data;
import org.revager.app.model.ResiData;
import org.revager.app.model.schema.Meeting;

/**
 * This class manages the meetings.
 */
public class MeetingManagement {

	/**
	 * Dummy meeting
	 */
	private Meeting dummyMeeting = null;

	private final String DUMMY_MEETING_ID = "DummyMeeting:xEUcr6cU5lLsiyuW";

	/**
	 * Instantiates the meeting management.
	 */
	MeetingManagement() {
		super();
	}

	/**
	 * Reference to the instance of the Resi data model.
	 */
	private ResiData resiData = Data.getInstance().getResiData();

	/**
	 * Checks that the given meeting is complete and consistent before it is
	 * stored in the review: date, start and end must be set and the meeting
	 * must not end before it starts.
	 *
	 * @param meet
	 *            the meeting to check
	 *
	 * @throws NullPointerException
	 *             if the meeting is null
	 * @throws IllegalArgumentException
	 *             if the meeting is incomplete or inconsistent
	 */
	private void checkMeeting(Meeting meet) {
		Objects.requireNonNull(meet, "Meeting must not be null.");

		if (meet.getPlannedDate() == null || meet.getPlannedStart() == null || meet.getPlannedEnd() == null) {
			throw new IllegalArgumentException("Meeting needs a date, a start time and an end time.");
		}

		if (meet.getPlannedEnd().before(meet.getPlannedStart())) {
			throw new IllegalArgumentException("Meeting must not end before it starts.");
		}
	}

	private Meeting findDummyMeeting() {
		for (Meeting m : resiData.getReview().getMeetings()) {
			if (m.getPlannedLocation().equals(DUMMY_MEETING_ID)) {
				return m;
			}
		}

		return null;
	}

	public void initDummyMeeting() {
		dummyMeeting = findDummyMeeting();

		if (dummyMeeting == null) {
			Calendar dummyDate = new GregorianCalendar();

			dummyMeeting = new Meeting();

			dummyMeeting.setPlannedDate(dummyDate);
			dummyMeeting.setPlannedStart(dummyDate);
			dummyMeeting.setPlannedEnd(dummyDate);
			dummyMeeting.setPlannedLocation(DUMMY_MEETING_ID);

			addMeeting(dummyMeeting);
		}
	}

	/**
	 * Returns the meetings of the review.
	 * 
	 * @return the meetings
	 */
	public List<Meeting> getMeetings() {
		List<Meeting> meetings = new ArrayList<Meeting>();

		for (Meeting m : resiData.getReview().getMeetings()) {
			if (m != dummyMeeting) {
				meetings.add(m);
			}
		}

		return meetings;
	}

	/**
	 * Gets the predecessor meeting.
	 * 
	 * @param curMeet
	 *            the current meeting
	 * 
	 * @return the predecessor meeting
	 */
	public Meeting getPredecessorMeeting(Meeting curMeet) {
		ProtocolComparator comp = Application.getInstance().getProtocolComp();
		Meeting meet = null;

		for (int i = getMeetings().size() - 1; i >= 0; i--) {
			meet = getMeetings().get(i);

			if (meet.getCanceled() == null && meet.getProtocol() != null) {
				if (comp.compare(curMeet.getProtocol(), meet.getProtocol()) > 0) {
					return meet;
				}
			}
		}

		return null;
	}

	/**
	 * Adds the given meeting.
	 * 
	 * @param date
	 *            the date
	 * @param start
	 *            the start time
	 * @param end
	 *            the end time
	 * @param location
	 *            the location
	 * 
	 * @return the meeting
	 *
	 * @throws IllegalArgumentException
	 *             if date, start or end is missing or the meeting ends before
	 *             it starts
	 */
	public Meeting addMeeting(Calendar date, Calendar start, Calendar end, String location) {
		Meeting meeting = new Meeting();

		meeting.setPlannedDate(date);
		meeting.setPlannedStart(start);
		meeting.setPlannedEnd(end);
		meeting.setPlannedLocation(location);

		addMeeting(meeting);

		return meeting;
	}

	/**
	 * Adds the given meeting to the review.
	 *
	 * @param meet
	 *            the meeting
	 *
	 * @throws IllegalArgumentException
	 *             if date, start or end is missing or the meeting ends before
	 *             it starts
	 */
	public void addMeeting(Meeting meet) {
		checkMeeting(meet);

		if (meet.getComments() == null) {
			meet.setComments("");
		}

		if (!resiData.getReview().getMeetings().contains(meet)) {
			resiData.getReview().getMeetings().add(meet);

			Collections.sort(resiData.getReview().getMeetings(), Application.getInstance().getMeetingComp());

			resiData.fireDataChanged();
		}
	}

	/**
	 * Removes the given meeting from the review.
	 * 
	 * @param meet
	 *            the meeting
	 */
	public void removeMeeting(Meeting meet) {
		resiData.getReview().getMeetings().remove(meet);

		resiData.fireDataChanged();
	}

	/**
	 * Removes the given meeting from the review.
	 *
	 * @param meetIndex
	 *            the index of the meeting in the list of getMeetings()
	 *
	 * @throws IndexOutOfBoundsException
	 *             if there is no meeting with the given index
	 */
	public void removeMeeting(int meetIndex) {
		/*
		 * Before, the index was used on the internal list which also contains
		 * the hidden dummy meeting. So the wrong meeting could be removed.
		 */
		List<Meeting> meetings = getMeetings();
		int size = meetings.size();

		if (meetIndex < 0 || meetIndex >= size) {
			throw new IndexOutOfBoundsException(
					"Meeting index " + meetIndex + " is out of range (number of meetings: " + size + ").");
		}

		removeMeeting(meetings.get(meetIndex));
	}

	/**
	 * Replaces an existing Meeting by another one.
	 *
	 * @param oldMeet
	 *            the old meeting
	 * @param newMeet
	 *            the new meeting
	 *
	 * @throws IllegalArgumentException
	 *             if the old meeting is not part of the review or the new
	 *             meeting is incomplete or inconsistent
	 */
	public void editMeeting(Meeting oldMeet, Meeting newMeet) {
		Objects.requireNonNull(oldMeet, "Old meeting must not be null.");
		checkMeeting(newMeet);

		List<Meeting> meetings = resiData.getReview().getMeetings();

		/*
		 * Before, nothing happened if the old meeting did not exist and the
		 * user's changes were lost without notice.
		 */
		if (!meetings.contains(oldMeet)) {
			throw new IllegalArgumentException("The meeting to be edited is not part of the review.");
		}

		int index = meetings.indexOf(oldMeet);

		meetings.remove(oldMeet);
		meetings.add(index, newMeet);

		resiData.fireDataChanged();
	}

	/**
	 * Sets the meeting comment.
	 * 
	 * @param comm
	 *            the comment
	 * @param meet
	 *            the meeting
	 */
	public void setMeetingComment(String comm, Meeting meet) {
		meet.setComments(comm);

		resiData.fireDataChanged();
	}

	/**
	 * Gets the meeting comment.
	 * 
	 * @param meet
	 *            the meeting
	 * 
	 * @return the meeting comment
	 */
	public String getMeetingComment(Meeting meet) {
		return meet.getComments();
	}

	/**
	 * Sets the reason for which the meeting is canceled.
	 * 
	 * @param cancel
	 *            the reason
	 * @param meet
	 *            the meeting
	 */
	public void setMeetingCanceled(String cancel, Meeting meet) {
		meet.setCanceled(cancel);

		resiData.fireDataChanged();
	}

	/**
	 * Checks if the meeting is canceled.
	 * 
	 * @param meet
	 *            the meeting
	 * 
	 * @return true, if the meeting is canceled
	 */
	public boolean isMeetingCanceled(Meeting meet) {
		if (meet.getCanceled() != null) {
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Gets the reason for which the meeting canceled.
	 * 
	 * @param meet
	 *            the meeting
	 * 
	 * @return the reason for which the meeting canceled
	 */
	public String getMeetingCanceled(Meeting meet) {
		return meet.getCanceled();
	}

}
