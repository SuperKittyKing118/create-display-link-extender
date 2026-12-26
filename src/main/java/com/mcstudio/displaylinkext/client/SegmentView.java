package com.mcstudio.displaylinkext.client;

import com.simibubi.create.foundation.gui.ModularGuiLine;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import java.util.ArrayList;
import java.util.List;
import net.createmod.catnip.data.Couple;
import net.minecraft.client.gui.components.AbstractWidget;

public class SegmentView {
   public final int index;
   public final Couple<ModularGuiLine> lines = Couple.create(ModularGuiLine::new);
   public final ModularGuiLine lineRow = new ModularGuiLine();
   public final List<ModularGuiLine> rows = new ArrayList<>();
   public ScrollInput lineSelector;
   public AbstractWidget lineLabel;

   public SegmentView(int index) {
      this.index = index;
      this.rows.add((ModularGuiLine)this.lines.getFirst());
      this.rows.add((ModularGuiLine)this.lines.getSecond());
   }
}
