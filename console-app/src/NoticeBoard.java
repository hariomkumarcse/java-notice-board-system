import java.time.LocalDate;
import java.util.ArrayList;
class Notice
{
	private int noticeId;
	private String title;
	private Category category;
	private LocalDate eventDate;
	private String description;

	void setNoticeId(int noticeId)
	{
		this.noticeId = noticeId;
	}
	
	int getNoticeId()
	{
		return noticeId;
	}
	void setTitle(String title)
	{
		this.title = title;
	}
	void setCategory(Category category)
	{
		this.category = category;
	}
	Category getCategory()
	{
		return category;
	}
	void setEventDate(LocalDate eventDate)
	{
		this.eventDate = eventDate;
	}
	void setDescription(String description)
	{
		this.description = description;
	}
	
	void publishNotice() throws EmptyTitleException, EmptyDescriptionException, InvalidCategoryException, DescriptionLengthException, UniqueNoticeIDException, PastDateException
	{
		if(title==null||title.trim().length()==0)
			throw new EmptyTitleException("Notice title is empty");

		else if(description==null||description.trim().length()==0)
			throw new EmptyDescriptionException("Notice ");

		else if(category==null||category.getId()==0||
category.getTitle().trim().length()==0||category.getTitle()==null)
			throw new InvalidCategoryException("Notice category is not correct.");

		else if(description.length()>500)
			throw new DescriptionLengthException("Notice is longer than 500 characters");

		else if(NoticeFolder.isDuplicate(this))
			throw new UniqueNoticeIDException("Notice ID is repeated");

		else if(eventDate.isBefore(LocalDate.now()))
			throw new PastDateException("Notice date is in past");
		else
		{
			System.out.println("Notice Id: " + noticeId);
			System.out.println("Title: " + title);
			System.out.println("Category: " + category.getTitle());
			System.out.println("Event Date: " + eventDate);
			System.out.println("Description: " + description);

		}
	}

}
class Category
{
	int id;
	String title;
	
	Category(int id, String title)
	{
		this.id = id;
		this.title = title;
	}
	String getTitle()
	{
		return title;
	}
	int getId()
	{
		return id;
	}
}
class EmptyTitleException extends Exception
{
	EmptyTitleException(String message)
	{
		super(message);
	}	
}
class EmptyDescriptionException extends Exception
{
	EmptyDescriptionException(String message)
	{
		super(message);
	}
}
class InvalidCategoryException extends Exception
{
	InvalidCategoryException(String message)
	{
		super(message);
	}
}
class DescriptionLengthException extends Exception
{
	DescriptionLengthException(String message)
	{
		super(message);
	}
}
class UniqueNoticeIDException extends Exception
{
	UniqueNoticeIDException(String message)
	{
		super(message);
	}
}
class PastDateException extends Exception
{
	PastDateException(String message)
	{
		super(message);
	}
}

class NoticeFolder
{
	static ArrayList<Notice> notices = new ArrayList<>();
	static void addNotice(Notice notice)
	{
		notices.add(notice);
	}
	static boolean isDuplicate(Notice noticeToCheck)
	{
		int occurence = 0;
		for(Notice notice: notices)
		{
			if(notice.getNoticeId() == noticeToCheck.getNoticeId())
				occurence++;
		}
		if(occurence>1)
			return true;
		return false;
	}
}

class NoticeBoard
{
	public static void main(String[] args) 
	{
		Notice notice1 = new Notice();
		Category category1 = new Category(21,"Java");
		notice1.setNoticeId(121);
		notice1.setTitle("Java Training Test");
		notice1.setEventDate(LocalDate.of(2026,06,01));
		notice1.setCategory(category1);
		/*if(!NoticeFolder.isDuplicate(notice1))
			NoticeFolder.addNotice(notice1); */

		notice1.setDescription("Monday is the test of java training and present every one");
		NoticeFolder.addNotice(notice1);
		//System.out.println("");
		
		try
		{
			notice1.publishNotice();
		}
		catch(EmptyTitleException ete)
		{
				System.out.println(ete.getMessage());

		}
		catch(EmptyDescriptionException ede)
		{
				System.out.println(ede.getMessage());

		}
		catch(InvalidCategoryException ice)
		{
				System.out.println(ice.getMessage());

		}
		catch(DescriptionLengthException idle)
		{
				System.out.println(idle.getMessage());

		}
		catch(UniqueNoticeIDException unie)
		{
				System.out.println(unie.getMessage());

		}
		catch(PastDateException pde)
		{
				System.out.println(pde.getMessage());

		}
		
	}
}