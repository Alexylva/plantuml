/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2024, Arnaud Roques
 *
 * Project Info:  https://plantuml.com
 * 
 * If you like this project or if you find it useful, you can support us at:
 * 
 * https://plantuml.com/patreon (only 1$ per month!)
 * https://plantuml.com/paypal
 * 
 * This file is part of PlantUML.
 *
 * PlantUML is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * PlantUML distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public
 * License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301,
 * USA.
 *
 *
 * Original Author:  Arnaud Roques
 *
 *
 */
package net.sourceforge.plantuml.wbs;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.sourceforge.plantuml.klimt.UTranslate;
import net.sourceforge.plantuml.klimt.drawing.UGraphic;
import net.sourceforge.plantuml.klimt.font.StringBounder;
import net.sourceforge.plantuml.klimt.geom.XDimension2D;
import net.sourceforge.plantuml.klimt.shape.TextBlock;
import net.sourceforge.plantuml.style.ISkinParam;
import net.sourceforge.plantuml.utils.Direction;

class Fork extends WBSTextBlock {

	private final List<TextBlock> stemMains = new ArrayList<>();
	private final List<ITF> right = new ArrayList<>();

	final private double delta1x = 20;
	final private double deltay = 40;

	public Fork(ISkinParam skinParam, WElement idea) {
		this(skinParam, idea, 1);
	}

	public Fork(ISkinParam skinParam, WElement idea, int forkLevel) {
		super(idea.withBackColor(skinParam), idea.getStyleBuilder(), idea.getLevel(), idea.getStereotype());
		if (idea.getLevel() != 0)
			throw new IllegalArgumentException();

		WElement current = idea;
		stemMains.add(buildMain(current));

		for (int level = 1; level < forkLevel; level++) {
			final WElement next = getFirstChild(current);
			if (next == null)
				break;
			current = next;
			stemMains.add(buildMain(current));
		}

		for (WElement child : current.getChildren(Direction.RIGHT))
			this.right.add(ITFComposed.build2(skinParam, child));
	}

	private static WElement getFirstChild(WElement element) {
		final Collection<WElement> rightChildren = element.getChildren(Direction.RIGHT);
		if (rightChildren.isEmpty() == false)
			return rightChildren.iterator().next();
		final Collection<WElement> leftChildren = element.getChildren(Direction.LEFT);
		if (leftChildren.isEmpty() == false)
			return leftChildren.iterator().next();
		return null;
	}

	public void drawU(final UGraphic ug) {
		final StringBounder stringBounder = ug.getStringBounder();

		final List<XDimension2D> stemDims = new ArrayList<>();
		double maxStemWidth = 0;
		for (TextBlock stem : stemMains) {
			final XDimension2D dim = stem.calculateDimension(stringBounder);
			stemDims.add(dim);
			maxStemWidth = Math.max(maxStemWidth, dim.getWidth());
		}

		if (right.size() == 0) {
			drawStemOnly(ug, stringBounder, stemDims, maxStemWidth);
			return;
		}

		drawStemWithFork(ug, stringBounder, stemDims, maxStemWidth);
	}

	private void drawStemOnly(UGraphic ug, StringBounder stringBounder, List<XDimension2D> stemDims,
			double maxStemWidth) {
		double y = 0;
		for (int i = 0; i < stemMains.size(); i++) {
			final XDimension2D dim = stemDims.get(i);
			final double x = (maxStemWidth - dim.getWidth()) / 2;
			stemMains.get(i).drawU(ug.apply(new UTranslate(x, y)));
			if (i < stemMains.size() - 1) {
				drawLine(ug, maxStemWidth / 2, y + dim.getHeight(), maxStemWidth / 2, y + dim.getHeight() + deltay);
			} else {
				drawLine(ug, maxStemWidth / 2, y + dim.getHeight(), maxStemWidth / 2,
						y + dim.getHeight() + deltay / 2);
			}
			y += dim.getHeight() + deltay;
		}
	}

	private void drawStemWithFork(UGraphic ug, StringBounder stringBounder, List<XDimension2D> stemDims,
			double maxStemWidth) {
		final double stemTotalHeight = computeStemTotalHeight(stemDims);
		final double yHLine = stemTotalHeight - deltay / 2;
		final double yChildren = stemTotalHeight;

		double x = 0;
		final double firstX = right.get(0).getT1(stringBounder).getX();
		double lastX = firstX;
		for (ITF child : right) {
			lastX = x + child.getT1(stringBounder).getX();
			drawLine(ug, lastX, yHLine, lastX, yChildren);
			child.drawU(ug.apply(new UTranslate(x, yChildren)));
			x += child.calculateDimension(stringBounder).getWidth() + delta1x;
		}

		final double centerX;
		if (lastX > firstX) {
			drawLine(ug, firstX, yHLine, lastX, yHLine);
			centerX = firstX + (lastX - firstX) / 2;
		} else {
			centerX = firstX;
			final XDimension2D fullDim = calculateDimension(stringBounder);
			final double stemCenterX = fullDim.getWidth() / 2;
			drawLine(ug, firstX, yHLine, stemCenterX, yHLine);
		}

		double y = 0;
		for (int i = 0; i < stemMains.size(); i++) {
			final XDimension2D dim = stemDims.get(i);
			final double stemX = centerX - dim.getWidth() / 2;
			stemMains.get(i).drawU(ug.apply(new UTranslate(stemX, y)));

			final double lineStartY = y + dim.getHeight();
			final double lineEndY;
			if (i < stemMains.size() - 1)
				lineEndY = y + dim.getHeight() + deltay;
			else
				lineEndY = yHLine;

			drawLine(ug, centerX, lineStartY, centerX, lineEndY);
			y += dim.getHeight() + deltay;
		}
	}

	private double computeStemTotalHeight(List<XDimension2D> stemDims) {
		double result = 0;
		for (XDimension2D dim : stemDims)
			result += dim.getHeight() + deltay;
		return result;
	}

	public XDimension2D calculateDimension(StringBounder stringBounder) {
		double childrenWidth = 0;
		double childrenHeight = 0;
		for (ITF child : right) {
			final XDimension2D childDim = child.calculateDimension(stringBounder);
			childrenHeight = Math.max(childrenHeight, childDim.getHeight());
			childrenWidth += childDim.getWidth();
		}

		double stemTotalHeight = 0;
		double maxStemWidth = 0;
		for (TextBlock stem : stemMains) {
			final XDimension2D dim = stem.calculateDimension(stringBounder);
			stemTotalHeight += dim.getHeight() + deltay;
			maxStemWidth = Math.max(maxStemWidth, dim.getWidth());
		}

		final double width = Math.max(maxStemWidth, childrenWidth);
		final double height = stemTotalHeight + childrenHeight;
		return new XDimension2D(width, height);
	}

}
