package multitask2.view;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record Button(String label, Rectangle rectangle) {
	
	public Button {
		Objects.requireNonNull(label);
		Objects.requireNonNull(rectangle);
		rectangle = new Rectangle(rectangle);
	}
	
	@Override
	public Rectangle rectangle() {
		return new Rectangle(rectangle);
	}
	
	public boolean contains(int x, int y) {
		return rectangle.contains(x, y);
	}
	
	public static List<Button> centeredButtons(List<String> labels, int centerX, int centerY, int width, int height, int space) {
		Objects.requireNonNull(labels);
		if (centerX < 0 || centerY < 0 || height < 0 || width < 0 || space < 0) {
			throw new IllegalArgumentException("Number parameters must be positive.");
		}
		ArrayList<Button> listButton = new ArrayList<>();
		int size = labels.size();
		int y = centerY - (size * height + (size - 1) * space) / 2;
		//for(String label : labels) {
		labels.forEach(l -> {
			listButton.add(new Button(l, new Rectangle(centerX - (width / 2), y, width, height)));			//demander a ia pk ça marche pas
			y += height + space;
		});
			
		//}
		return List.copyOf(listButton);
	}
	
}
